import type { HealthResponse } from "../types/health";
import { fetchJson } from "./apiClient";

export async function getBackendHealth() : Promise<HealthResponse> {
    return fetchJson<HealthResponse>(
        `/api/health`,
        "backend helth check"
    );
}