import axios from "axios";
import type { ErrorResponse } from "../types";

export function getApiErrorMessage(error: unknown, fallback: string): string {
  let responseData: unknown = error;

  if (axios.isAxiosError(error)) {
    responseData = error.response?.data;
  }

  if (typeof responseData === "object" && responseData !== null) {
    const apiError = responseData as Partial<ErrorResponse>

    if (typeof apiError.error === "string" && apiError.error.trim()) {
      return apiError.error.trim();
    }
  }
  return fallback
}