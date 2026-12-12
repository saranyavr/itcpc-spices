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

export interface SellerWallet {
  sellerId: number;
  availableBalance: number;
}

export interface Withdrawal {
  id: number;
  amount: number;
  status: 'PENDING' | 'PROCESSING' | 'SUCCESS' | 'FAILED' | string;
  referenceId: string;
  createdAt: string;
}
