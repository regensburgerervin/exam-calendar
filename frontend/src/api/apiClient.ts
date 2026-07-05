const apiBaseUrl = import.meta.env.VITE_API_BASE_URL;

export async function fetchJson<TResponse>(
    path: string,
    errorMessage: string
): Promise<TResponse> {
    const url = `${apiBaseUrl}${path}`;

    const response = await fetch(url);
    if (!response.ok) {
        throw new Error(
            `Failed to fetch ${errorMessage}. Backend responded with status: ${response.status}`
        );
    }

    const data = await response.json();

    return data as TResponse;
}