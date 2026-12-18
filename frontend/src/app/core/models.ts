export interface PriceEntry {
  id: number;
  priceDate: string;
  openPrice: number;
  closePrice: number | null;
}

export interface AppNotification {
  id: number;
  type: string;
  message: string;
  createdAt: string;
}

export interface Auction {
  auctionId: number;
  lotId: number;
  auctioneerId: number;
  startingPrice: number;
  currentHighestBid: number | null;
  startTime: string;
  endTime: string;
  status: string;
}

export interface AppUser {
  userId: number;
  fullName: string;
  email: string;
  username: string;
  phoneNumber: string;
  role: string;
  traderType: string | null;
  status: string;
}

export interface Wallet {
  sellerId: number;
  balancePaise: number;
  balance: number;
  currency: string;
  updatedAt: string | null;
}

export type WalletTxType = 'PAYMENT_CREDIT' | 'REFUND_REVERSAL' | 'PAYOUT' | 'WITHDRAWAL' | 'WITHDRAWAL_REVERSAL';

export interface WalletTransaction {
  id: number;
  type: WalletTxType;
  amountPaise: number;
  balanceAfterPaise: number;
  paymentId: number | null;
  reference: string;
  description: string | null;
  createdAt: string;
}

export interface PayoutBody {
  amountPaise: number;
  reference: string;
  note?: string;
}

export interface PayoutAccount {
  configured: boolean;
  method: 'BANK' | 'UPI' | null;
  accountHolder: string | null;
  destination: string | null;
  payoutsEnabled: boolean;
  minWithdrawalPaise: number;
}

export interface PayoutAccountBody {
  method: 'BANK' | 'UPI';
  accountHolder: string;
  accountNumber?: string;
  ifsc?: string;
  upiId?: string;
}

export interface Withdrawal {
  id: number;
  sellerId: number;
  amountPaise: number;
  status: 'PENDING' | 'PROCESSING' | 'PROCESSED' | 'FAILED' | 'REVERSED';
  method: string;
  destination: string;
  utr: string | null;
  failureReason: string | null;
  createdAt: string;
  updatedAt: string;
}
