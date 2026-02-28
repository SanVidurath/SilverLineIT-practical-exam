// Base URL of the Spring Boot backend API.
// All API functions in this file use this constant to avoid repeating the URL.
const API_BASE_URL = "http://localhost:8080/api/v1/files";

/**
 * Uploads a file to the backend API.
 * Uses XMLHttpRequest instead of fetch so we can track upload progress
 * and update the progress bar in real time.
 *
 * @param {File} file - the file object selected by the user
 * @param {Function} onProgress - callback that receives progress percentage (0-100)
 * @returns {Promise} resolves with the saved file metadata DTO on success
 */
export const uploadFile = (file, onProgress) => {
    // FormData is required for multipart file uploads
    const formData = new FormData();
    formData.append("file", file);

    return new Promise((resolve, reject) => {
        // XMLHttpRequest is used here specifically because fetch does not
        // support upload progress events natively
        const xhr = new XMLHttpRequest();

        // Listen to the upload progress event and calculate percentage.
        // This is written as a named variable for readability.
        xhr.upload.onprogress = (progressEvent) => {
            if (progressEvent.lengthComputable) {
                const progressPercentage = Math.round(
                    (progressEvent.loaded / progressEvent.total) * 100
                );
                onProgress(progressPercentage);
            }
        };

        // Resolve or reject the promise based on the response status
        xhr.onload = () => {
            if (xhr.status >= 200 && xhr.status < 300) {
                resolve(JSON.parse(xhr.responseText));
            } else {
                // Parse the structured error response from GlobalExceptionHandler
                const errorResponse = JSON.parse(xhr.responseText);
                reject(new Error(errorResponse.message || "Upload failed."));
            }
        };

        // Reject the promise on network errors (e.g. backend is not running)
        xhr.onerror = () => {
            reject(new Error("Network error. Please check if the backend is running."));
        };

        xhr.open("POST", `${API_BASE_URL}/upload`);
        xhr.send(formData);
    });
};

/**
 * Fetches metadata for all uploaded files from the backend.
 *
 * @returns {Promise<Array>} resolves with an array of file metadata DTOs
 */
export const getAllFiles = async () => {
    // Written as a separate variable for readability
    const response = await fetch(`${API_BASE_URL}`);

    if (!response.ok) {
        const errorResponse = await response.json();
        throw new Error(errorResponse.message || "Failed to fetch files.");
    }

    return response.json();
};

/**
 * Builds the download URL for a given file name.
 * The actual download is triggered by the browser when this URL is visited.
 * No fetch call is needed - we let the browser handle the file download natively.
 *
 * @param {string} fileName - the unique file name stored in the database (fileUrl field)
 * @returns {string} the full download URL
 */
export const getDownloadUrl = (fileName) => {
    return `${API_BASE_URL}/download/${encodeURIComponent(fileName)}`;
};