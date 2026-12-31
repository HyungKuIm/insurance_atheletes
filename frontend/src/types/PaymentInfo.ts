export interface PaymentInfo {
    policyId: number;
    policyNumber: string;
    productName: string;
    companyName: string;
    athleteName: string;
    startDate: string;
    endDate: string;
    policyStatus: string;

    paymentId: number;
    installmentNo: number;
    premiumAmount: number;
    // dueDate: string | null;
    // paidAt: string | null;
    // paymentMethod: string | null;
    paymentStatus: string;
}