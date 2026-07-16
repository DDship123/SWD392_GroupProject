import axios from 'axios';
import type { ApiError } from '../types/api';
export const errorMessage = (error: unknown): string => axios.isAxiosError<ApiError>(error) ? error.response?.data.message ?? error.message : 'Đã xảy ra lỗi không xác định.';
