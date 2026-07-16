export interface ApiMessage {
  message: string;
}

export interface ApiError {
  status?: number;
  message: string;
  details?: any;
}

export interface PageResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  page: number;
  size: number;
}

export interface UserDto {
  id: number | string;
  email: string;
  fullName?: string;
  roles?: string[];
}

export interface AuthResponse {
  accessToken: string;
  tokenType?: string;
  expiresIn?: number;
  user?: UserDto;
}

export interface BrandDto {
  id: number;
  name: string;
}

export interface ListingDto {
  id: number | string;
  title: string;
  description?: string;
  price: number;
  negotiable?: boolean;
  location?: string;
  categoryId?: number;
  bicycle?: any;
  media?: Array<{ mediaUrl: string; mediaType: string; thumbnail?: boolean }>
}

export interface CreateListingPayload {
  title: string;
  description?: string;
  price: number;
  negotiable?: boolean;
  location?: string;
  categoryId?: number;
  bicycle?: any;
  media?: Array<{ mediaUrl: string; mediaType: string; displayOrder?: number; thumbnail?: boolean }>;
}
