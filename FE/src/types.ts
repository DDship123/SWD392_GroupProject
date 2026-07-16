export type ActiveView =
  | 'marketplace'
  | 'create-listing'
  | 'inspection-workflow'
  | 'system-overview'
  | 'login'
  | 'register'
  | 'seller-dashboard'
  | 'product-detail'
  | 'transaction-tracker'
  | 'transaction-complete'
  | 'orders'
  | 'profile'
  | 'my-listings'
  | 'inspection-history'
  | 'users'
  | 'listings'
  | 'reports'
export interface InspectionChecklist {
  frameIntegrity: 'Pass' | 'Fail';
  drivetrain: 'Pristine' | 'Excellent' | 'Great' | 'Good';
  wheelset: 'True & Sharp' | 'Excellent' | 'Good';
  safetyCheck: 'Verified' | 'Pass';
}

export interface Bike {
  id: string;
  name: string;
  brand: string;
  modelYear: number;
  price: number;
  originalPrice?: number;
  condition: 'Like New' | 'Excellent' | 'Pristine' | 'Great';
  frameSize: string;
  weight: string;
  frameMaterial: string;
  groupset: string;
  wheelset: string;
  brakeType: string;
  cassette: string;
  image: string;
  additionalImages?: string[];
  isVerified: boolean;
  sellerName: string;
  sellerAvatar: string;
  location: string;
  report: InspectionChecklist;
  description: string;
}

export interface ListingDraft {
  id: string;
  name: string;
  brand: string;
  modelYear: string;
  price: string;
  condition: string;
  frameSize: string;
  image: string;
  step: 1 | 2 | 3; // 1: Draft, 2: Inspection, 3: Published
  completionPercentage: number;
}

export interface InspectionItem {
  id: string;
  bikeModel: string;
  brand: string;
  seller: string;
  dateSubmitted: string;
  status: 'Pending' | 'In Progress' | 'Flagged' | 'Completed';
  thumbnail: string;
}

export interface PaymentSummary {
  subtotal: number;
  protectionFee: number;
  shipping: number;
  tax: number;
  total: number;
}

export interface ShippingAddress {
  name: string;
  street: string;
  city: string;
  zip: string;
}

export interface Order {
  orderId: string;
  bike: Bike;
  date: string;
  status: 'Order Placed' | 'Final Inspection' | 'Shipping' | 'Delivered';
  shippingAddress: ShippingAddress;
  paymentSummary: PaymentSummary;
}

export interface ChatMessage {
  id: string;
  sender: 'buyer' | 'inspector' | 'system';
  senderName: string;
  senderAvatar?: string;
  text: string;
  timestamp: string;
}

export interface SystemActivity {
  id: string;
  userName: string;
  userAvatar: string;
  action: string;
  targetItem: string;
  status: 'Approved' | 'Pending' | 'Rejected';
  time: string;
}

export interface PlatformKPI {
  activeListings: number;
  changeActive: number;
  monthlyTransactions: string;
  changeTransactions: number;
  flaggedUsers: number;
  changeFlagged: number;
}
