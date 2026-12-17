# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project state

An admin site for members and pro athletes, plus their insurance (package `com.oraclejava.insurance_atheletes`). The DB already has many tables (`athletes`, `insurance_policies`, `insurance_claims`, `injuries`, ...). Only `users` is mapped so far, as the member list at `/admin/users`. Login and Spring Security are deliberately not added yet. Note that the project name uses the spelling "atheletes", in the package, the DB name and the artifact. Keep that spelling for consistency.

## Architecture conventions

- Layers per feature: `entity` → `repository` (Spring Data JPA) → `service` (an interface plus a `*ServiceImpl` with `@Transactional(readOnly = true)`) → `controller` (`@Controller` returning Thymeleaf views under `/admin/...`).
- Entities map existing tables. Inspect the real schema first, e.g. `SHOW CREATE TABLE x`, and match the column names (for example `users.create_at`, not `created_at`, and `athletes.athelte_status`, which is misspelled in the DB). Table names are plural, so always set `@Table(name = ...)`. Because `ddl-auto: none`, a wrong mapping only fails at query time, not at startup or in `contextLoads`.
- Entities use `@Getter` + `@NoArgsConstructor(access = PROTECTED)`, not `@Data`. `@Data` on bidirectional relations causes `toString`/`hashCode` recursion. Map FKs only as `@ManyToOne(fetch = LAZY) @JoinColumn(...)`; don't also add a raw `Long xxxId` field on the same column. Load related data with fetch-join queries (see `AthleteRepository`).
- `athletes.user_id` is unique (1:1 with `users`), but `User.athletes` is mapped as a lazy `@OneToMany` on purpose: an inverse `@OneToOne` can't be lazy and would add a query per row in the user list. Users 5001–5010 are admins with no athlete row.
- Paging: the UI uses 1-based `page`, and the service converts to 0-based `PageRequest`. Lists show 10 rows per page, and the controller computes 10-page number blocks (`startPage` / `endPage`). Follow `UserController` + `templates/admin/users/list.html`.
- Forms: a form DTO in `dto` (Bean Validation, `@DateTimeFormat(iso = DATE)` on `LocalDate` fields so `<input type="date">` binds), entity-side `update(...)` methods (dirty checking, no setters), and PRG with a flash `message`. Checks that need the DB (duplicate email, team not in the selected sport) throw `FieldValidationException(field, msg)` from the service, and the controller turns it into `bindingResult.rejectValue`. The exception rolls back the transaction, so a partial update is never saved. See `UserController.edit` / `UserUpdateForm`.
- Deleting a user is a physical delete, allowed only when no other data references it (the user chose this over soft delete). `UserServiceImpl.getDeleteBlockers` counts referencing rows with native queries (`insurance_policies`, `injuries.athletes_id`, `consultations`, `retention_actions.manager_id`). With the current data, every user is blocked. A newly added FK table that references users/athletes must be added to that check, and as a fallback the service flushes and turns `DataIntegrityViolationException` into `DeleteNotAllowedException`.
- Create and edit share their inputs: `UserCreateForm extends UserUpdateForm` (adding password and an athlete flag), the template fragments `admin/users/form-fields :: userFields / athleteFields`, `static/js/user-form.js` (team list filtered by sport, athlete toggle), and `UserServiceImpl.validateAthleteFields`. Passwords are stored with BCrypt through the `PasswordEncoder` bean in `config/PasswordConfig`. Only `spring-security-crypto` is on the classpath, not Spring Security itself, so there is no login or CSRF yet.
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
