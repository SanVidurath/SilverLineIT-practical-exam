import { getDownloadUrl } from "../api/courseApi";

/**
 * FileList component.
 * Displays a table of all uploaded file metadata and provides
 * a download button for each file.
 *
 * Props:
 *   files      - array of file metadata DTOs from the backend
 *   isLoading  - boolean indicating whether files are being fetched
 *   errorMessage - string error message if the fetch failed
 */
const FileList = ({ files, isLoading, errorMessage }) => {

    /**
     * Formats a file size in bytes to a human readable string.
     * Written as a separate function for reusability and readability.
     *
     * @param {number} bytes - file size in bytes
     * @returns {string} formatted size string e.g. "1.23 MB"
     */
    const formatFileSize = (bytes) => {
        if (bytes < 1024) {
            return `${bytes} B`;
        } else if (bytes < 1024 * 1024) {
            // Convert to KB
            const kiloBytes = (bytes / 1024).toFixed(2);
            return `${kiloBytes} KB`;
        } else {
            // Convert to MB
            const megaBytes = (bytes / (1024 * 1024)).toFixed(2);
            return `${megaBytes} MB`;
        }
    };

    /**
     * Formats an ISO date string to a readable local date and time.
     * Written as a separate function for readability.
     *
     * @param {string} isoDateString - ISO 8601 date string from the backend
     * @returns {string} formatted date string e.g. "28/02/2026, 18:50"
     */
    const formatDate = (isoDateString) => {
        // Written as a separate variable for readability
        const dateObject = new Date(isoDateString);
        return dateObject.toLocaleString();
    };

    // Show loading state while files are being fetched
    if (isLoading) {
        return (
            <div className="card">
                <h2>Uploaded Files</h2>
                <p className="empty-message">Loading files...</p>
            </div>
        );
    }

    // Show error state if the fetch failed
    if (errorMessage) {
        return (
            <div className="card">
                <h2>Uploaded Files</h2>
                <p className="error-message">{errorMessage}</p>
            </div>
        );
    }

    return (
        <div className="card">
            <h2>Uploaded Files</h2>

            {/* Show empty state if no files have been uploaded yet */}
            {files.length === 0 ? (
                <p className="empty-message">No files uploaded yet.</p>
            ) : (
                <table>
                    <thead>
                        <tr>
                            <th>File Name</th>
                            <th>Type</th>
                            <th>Size</th>
                            <th>Upload Date</th>
                            <th>Download</th>
                        </tr>
                    </thead>
                    <tbody>
                        {files.map((file) => (
                            // Use file.id as the key since it is a unique
                            // database-generated identifier
                            <tr key={file.id}>
                                <td>{file.fileName}</td>
                                <td>{file.fileType}</td>
                                <td>{formatFileSize(file.fileSize)}</td>
                                <td>{formatDate(file.uploadDate)}</td>
                                <td>
                                    {/*
                                      * Using an anchor tag instead of fetch for download.
                                      * The browser handles the file download natively
                                      * when the Content-Disposition header is set to
                                      * "attachment" by the backend.
                                      */}
                                    <a
                                        href={getDownloadUrl(file.fileUrl)}
                                        download
                                    >
                                        <button className="btn-download">
                                            Download
                                        </button>
                                    </a>
                                </td>
                            </tr>
                        ))}
                    </tbody>
                </table>
            )}
        </div>
    );
};

export default FileList;