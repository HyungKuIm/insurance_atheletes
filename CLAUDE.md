# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project state

An admin site for members and pro athletes, plus their insurance (package `com.oraclejava.insurance_atheletes`). The DB already has many tables (`athletes`, `insurance_policies`, `insurance_claims`, `injuries`, ...). Only `users` is mapped so far, as the member list at `/admin/users`. Login and Spring Security are deliberately not added yet. Note that the project name uses the spelling "atheletes", in the package, the DB name and the artifact. Keep that spelling for consistency.

## Architecture conventions

- Layers per feature: `entity` → `repository` (Spring Data JPA) → `service` (an interface plus a `*ServiceImpl` with `@Transactional(readOnly = true)`) → `controller` (`@Controller` returning Thymeleaf views under `/admin/...`).
- Entities map existing tables. Inspect the real schema first, e.g. `SHOW CREATE TABLE x`, and match the column names (for example `users.create_at`, not `created_at`, and `athletes.athelte_status`, which is misspelled in the DB). Table names are plural, so always set `@Table(name = ...)`. Because `ddl-auto: none`, a wrong mapping only fails at query time, not at startup or in `contextLoads`.
- Entities use `@Getter` + `@NoArgsConstructor(access = PROTECTED)`, not `@Data`. `@Data` on bidirectional relations causes `toString`/`hashCode` recursion. Map FKs only as `@ManyToOne(fetch = LAZY) @JoinColumn(...)`; don't also add a raw `Long xxxId` field on the same column. Load related data with fetch-join queries (see `AthleteRepository`).
- `athletes.user_id` is unique (1:1 with `users`), but `User.athletes` is mapped as a lazy `@OneToMany` on purpose: an inverse `@OneToOne` can't be lazy and would add a query per row in the user list. Users 5001–5010 are admins with no athlete row.
- Paging: the UI uses 1-based `page`, and the service converts to 0-based `PageRequest`. Lists show 10 rows per page. Build `PageNav.of(page, request)` in the controller and render `fragments/pagination :: pagination(${nav})`. `nav.url(p)` keeps the current search params. Use `PageNav.isOutOfRange` to redirect to the last page.
- Athlete list (`/admin/atheletes`, spelled to match the project): `AthleteRepository.searchAthletes` is one native query with null-means-ignore filters, returning the `AthleteListRow` projection. "Insured" means a policy with `policy_status = 'ACTIVE'`. "Churn risk" is the latest `churn_predictions` row for that active policy, and many active policies have none, shown as "미예측" (not predicted). Athlete names link to `/admin/users/{userId}`. `AthleteStatus` has Korean `label`s for display.
- Forms: a form DTO in `dto` (Bean Validation, `@DateTimeFormat(iso = DATE)` on `LocalDate` fields so `<input type="date">` binds), entity-side `update(...)` methods (dirty checking, no setters), and PRG with a flash `message`. Checks that need the DB (duplicate email, team not in the selected sport) throw `FieldValidationException(field, msg)` from the service, and the controller turns it into `bindingResult.rejectValue`. The exception rolls back the transaction, so a partial update is never saved. See `UserController.edit` / `UserUpdateForm`.
- Deleting a user is a physical delete, allowed only when no other data references it (the user chose this over soft delete). `UserServiceImpl.getDeleteBlockers` counts referencing rows with native queries (`insurance_policies`, `injuries.athletes_id`, `consultations`, `retention_actions.manager_id`). With the current data, every user is blocked. A newly added FK table that references users/athletes must be added to that check, and as a fallback the service flushes and turns `DataIntegrityViolationException` into `DeleteNotAllowedException`.
- Create and edit share their inputs: `UserCreateForm extends UserUpdateForm` (adding password and an athlete flag), the template fragments `admin/users/form-fields :: userFields / athleteFields`, `static/js/user-form.js` (team list filtered by sport, athlete toggle), and `UserServiceImpl.validateAthleteFields`. Passwords are stored with BCrypt through the `PasswordEncoder` bean in `config/PasswordConfig`. Only `spring-security-crypto` is on the classpath, not Spring Security itself, so there is no login or CSRF yet.
- Athlete detail (`/admin/atheletes/{id}`): `AthleteServiceImpl.getAthleteDetail` builds an `AthleteDetailView` from about 7 queries (fetch joins plus JPQL sums, with no N+1). It uses the user's own entities `Policies`, `Products`, `Companies`, `Injuries`, `RehabilitationRecords`, `Prediction`, `Payments` and `ClaimPayment`; don't create parallel entities for those tables. Premiums paid means `premium_payments.paid_at is not null` (PAID + LATE). Claims paid means `claim_payments` rows with status PAID. The headline churn prediction is the latest prediction on the active policy, otherwise the latest overall. Code→label and badge mappings live in the `@codeLabels` bean (`config/CodeLabels`), and risk levels in `RiskLevel` (label + icon, so risk is never shown by color alone).
- Consultations (`/admin/consultation`): `ConsultationRepository.search` is JPQL with null-means-ignore filters and fetch joins on to-one relations only (safe to page). The status tiles count all rows regardless of search filters, and clicking a tile filters by that status. `ConsultationType` / `ConsultationStatus` carry `label` (and `badge`). The detail page (`/admin/consultation/{id}`) runs 3 queries. Its only write action is the status change, `POST /admin/consultation/{id}/status` with param `newStatus`. The name is not `status` because `status` is the list filter carried along in `cond` for the back link. Any status can change to any other, and setting the same status is rejected with a flash error. Registration (`/admin/consultation/new`) has two steps. Without a valid `athleteId` it searches customers, reusing `AthleteService.searchAthletes`. With `athleteId` it shows the form, with the active policy preselected. The policy must belong to the customer (`FieldValidationException("policyId")`), and `satisfactionScore` is stored only when the status is `COMPLETED`. Athlete detail and consultation detail link to it with `athleteId` preset. Editing (`/admin/consultation/{id}/edit`) can't change the customer. Create and edit share their inputs, following the same pattern as users: `ConsultationCreateForm extends ConsultationUpdateForm` (adding `athleteId`), the fragments `admin/consultation/form-fields :: customerCard(showChange) / fields`, `static/js/consultation-form.js`, and the service helpers `resolvePolicy` / `satisfactionOf`. The edit POST binds both `form` and `cond`, which works because their field names don't overlap (`consultationType`/`consultationStatus` vs `type`/`status`). Deletion (`POST /admin/consultation/{id}/delete`) is a physical delete, since no table references `consultations`. It redirects to the list with the search params kept. When the requested page is now out of range, the list controller re-flashes `message` / `errorMessage` on its clamp redirect so the notice isn't lost. It shows the customer, the policy (with its latest `Prediction`) and that customer's full consultation history, and it returns a `ConsultationDetailView` record, so templates call its accessors with `()`.
- Known entity/DB mismatches not yet fixed (they will fail if queried): `Action` (`retention_actions`) declares `@ManyToOne` without `@JoinColumn` next to raw `Long xxxId` fields, but the DB columns are `prediction_id` / `manager_id`. `HistoryStatus.CANCELLED` should be `CANCELED` to match the DB values.
- Flash messages: `addFlashAttribute("message" | "errorMessage", ...)`, rendered by `fragments/alerts :: flash`.
- Admin layout without the layout dialect: every page composes `fragments/head :: head('Title')`, `fragments/header :: header` and `fragments/sidebar :: sidebar('menuKey')` inside `.admin-wrapper` / `.admin-content` (styles in `static/css/admin.css`). The `menuKey` highlights the sidebar item. Add new menu entries in `fragments/sidebar.html`. Pages must load `bootstrap.bundle.min.js` for the mobile offcanvas sidebar.

## Stack

- Java 17 (Gradle toolchain), Spring Boot 4.2.0, Gradle 9.9.4 wrapper
- Spring Web MVC + Thymeleaf for server-rendered pages. There is no separate frontend build.
- Spring Data JPA on MySQL (`mysql-connector-j`)
- Lombok (compile-only, with an annotation processor)
- WebJars for frontend assets: jQuery 4.0.0, Bootstrap 5.3.8, Font Awesome 6.7.2, plus `webjars-locator-lite`. Because of the locator, templates reference assets without versions, e.g. `/webjars/bootstrap/css/bootstrap.min.css`.

## Commands

On Windows use `gradlew.bat` (or `./gradlew` in Git Bash).

```
./gradlew bootRun                     # run the app (http://localhost:8080)
./gradlew build                       # compile + test + package jar
./gradlew test                        # run all tests (JUnit 5)
./gradlew test --tests "com.oraclejava.insurance_atheletes.InsuranceAtheletesApplicationTests"
./gradlew test --tests "*SomeTest.someMethod"   # single test method
```

## Database

Configuration lives in `src/main/resources/application.yml`. `application.properties` holds only the app name.

- MySQL at `localhost:3307` (a non-default port), schema `ins_atheletes`
- `spring.jpa.hibernate.ddl-auto: none` means Hibernate will **not** create or alter tables. The schema must already exist in MySQL and match the entities. Any new entity needs its table created manually (or through a migration tool, if one is added).
- `@SpringBootTest` tests (including `contextLoads`) start the full context and therefore need that MySQL instance running. `@WebMvcTest` slices run without a DB. `@DataJpaTest` tries to swap in an embedded DB by default, but none (such as H2) is on the classpath. So it will fail unless you add one or use `@AutoConfigureTestDatabase(replace = NONE)` against MySQL.
