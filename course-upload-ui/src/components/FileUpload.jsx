import { useState } from "react";
import { uploadFile } from "../api/courseApi";

// Allowed file types for client-side validation before sending to the backend.
// This mirrors the validation in the Spring Boot service layer.
// Written as a constant outside the component to avoid recreating it on every render.
const ALLOWED_FILE_TYPES = ["application/pdf", "video/mp4", "image/jpeg", "image/png"];

// Maximum file size in bytes (25MB).
// Written as a named constant to avoid magic numbers.
const MAX_FILE_SIZE_BYTES = 25 * 1024 * 1024;

/**
 * FileUpload component.
 * Handles file selection, client-side validation, upload progress,
 * and error/success feedback.
 *
 * Props:
 *   onUploadSuccess - callback function called when a file is successfully
 *                     uploaded, passes the new file metadata to the parent
 *                     so the file list can be refreshed without a full reload.
 */
const FileUpload = ({ onUploadSuccess }) => {
    // selectedFile holds the File object chosen by the user
    const [selectedFile, setSelectedFile] = useState(null);

    // uploadProgress holds the current upload percentage (0-100)
    const [uploadProgress, setUploadProgress] = useState(0);

    // errorMessage holds any validation or upload error to display to the user
    const [errorMessage, setErrorMessage] = useState("");

    // successMessage holds the success feedback after a completed upload
    const [successMessage, setSuccessMessage] = useState("");

    // isUploading tracks whether an upload is in progress to disable the button
    const [isUploading, setIsUploading] = useState(false);

    /**
     * Handles file input change event.
     * Validates the selected file type and size before setting state.
     * Client-side validation gives immediate feedback without a network round trip.
     *
     * @param {Event} event - the file input change event
     */
    const handleFileChange = (event) => {
        // Reset all previous messages when a new file is selected
        setErrorMessage("");
        setSuccessMessage("");
        setUploadProgress(0);

        // Written as a separate variable for readability
        const chosenFile = event.target.files[0];

        if (!chosenFile) {
            return;
        }

        // Validate file type against the allowed list
        if (!ALLOWED_FILE_TYPES.includes(chosenFile.type)) {
            setErrorMessage(
                "Invalid file type. Only PDF, MP4, JPG, and PNG are allowed."
            );
            setSelectedFile(null);
            return;
        }

        // Validate file size against the maximum allowed limit
        if (chosenFile.size > MAX_FILE_SIZE_BYTES) {
            setErrorMessage("File size exceeds the maximum allowed limit of 25MB.");
            setSelectedFile(null);
            return;
        }

        setSelectedFile(chosenFile);
    };

    /**
     * Handles the upload button click.
     * Calls the API and updates progress, success, and error state accordingly.
     */
    const handleUpload = async () => {
        if (!selectedFile) {
            setErrorMessage("Please select a file first.");
            return;
        }

        // Reset messages and set uploading state
        setErrorMessage("");
        setSuccessMessage("");
        setIsUploading(true);
        setUploadProgress(0);

        try {
            // Pass the progress callback so the progress bar updates in real time
            const savedFile = await uploadFile(selectedFile, (progressPercentage) => {
                setUploadProgress(progressPercentage);
            });

            setSuccessMessage(
                `"${savedFile.fileName}" uploaded successfully.`
            );

            // Notify the parent component so the file list refreshes
            onUploadSuccess(savedFile);

            // Reset the selected file after a successful upload
            setSelectedFile(null);

        } catch (error) {
            setErrorMessage(error.message);
            setUploadProgress(0);
        } finally {
            // Always re-enable the upload button regardless of outcome
            setIsUploading(false);
        }
    };

    return (
        <div className="card">
            <h2>Upload Course Material</h2>

            {/* File input - accepts only allowed types as a hint to the OS file picker */}
            <input
                type="file"
                accept=".pdf,.mp4,.jpg,.jpeg,.png"
                onChange={handleFileChange}
            />

            {/* Show selected file name for confirmation */}
            {selectedFile && (
                <p>Selected: <strong>{selectedFile.name}</strong></p>
            )}

            {/* Upload progress bar - only shown during an active upload */}
            {isUploading && (
                <div className="progress-container">
                    <div
                        className="progress-bar"
                        style={{ width: `${uploadProgress}%` }}
                    />
                </div>
            )}

            {/* Error and success messages */}
            {errorMessage && (
                <p className="error-message">{errorMessage}</p>
            )}
            {successMessage && (
                <p className="success-message">{successMessage}</p>
            )}

            <button
                className="btn-primary"
                onClick={handleUpload}
                disabled={isUploading || !selectedFile}
            >
                {isUploading ? `Uploading... ${uploadProgress}%` : "Upload"}
            </button>
        </div>
    );
};

export default FileUpload;