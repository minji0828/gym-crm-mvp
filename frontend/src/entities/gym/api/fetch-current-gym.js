import { apiRequest } from "../../../shared/api/client";

export function fetchCurrentGym() {
  return apiRequest("/gyms/current");
}
