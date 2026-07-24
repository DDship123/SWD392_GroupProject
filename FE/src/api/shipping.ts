import { get } from './client';

export async function getShippingQuote(destinationCity: string, method: string) {
  const params = new URLSearchParams({ destinationCity, method });
  return get(`/api/shipping/quote?${params.toString()}`);
}
