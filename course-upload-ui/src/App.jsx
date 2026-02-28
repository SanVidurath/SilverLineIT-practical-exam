import { useState, useEffect } from "react";
import FileUpload from "./components/FileUpload";
import FileList from "./components/FileList";
import { getAllFiles } from "./api/courseApi";
import "./index.css";

/**
 * Root application component.
 * Holds the shared state for the file list so both FileUpload and FileList
 * can access and update it without prop drilling through multiple levels.
 *
 * State is managed here (lifted up) because:
 *   - FileUpload needs to add a new file to the list after a successful upload
 *   - FileList needs to read and display the current file list
 */
const App = () => {
    // files holds the array of file metadata DTOs fetched from the backend
    const [files, setFiles] = useState([]);

    // isLoading tracks whether the initial file fetch is in progress
    const [isLoading, setIsLoading] = useState(true);

    // errorMessage holds any error that occurs during the file list fetch
    const [errorMessage, setErrorMessage] = useState("");

    /**
     * Fetches all uploaded files from the backend on initial component mount.
     * useEffect with an empty dependency array runs only once after the
     * first render, equivalent to componentDidMount in class components.
     */
    useEffect(() => {
        fetchAllFiles();
    }, []);

    /**
     * Fetches all file metadata from the backend API and updates state.
     * Written as a named function rather than inline in useEffect so it
     * can be called from multiple places if needed.
     */
    const fetchAllFiles = async () => {
        setIsLoading(true);
        setErrorMessage("");

        try {
            // Written as a separate variable for readability
            const fetchedFiles = await getAllFiles();
            setFiles(fetchedFiles);
        } catch (error) {
            setErrorMessage(error.message);
        } finally {
            setIsLoading(false);
        }
    };

    /**
     * Called by FileUpload after a successful upload.
     * Adds the newly uploaded file to the existing list without
     * making another API call to fetch all files again.
     *
     * @param {Object} newFile - the file metadata DTO returned by the upload endpoint
     */
    const handleUploadSuccess = (newFile) => {
        // Spread the existing files and append the new one at the end
        setFiles((existingFiles) => [...existingFiles, newFile]);
    };

    return (
        <div>
            <h1>Course Content Upload System</h1>

            {/* FileUpload receives the success callback to update the list */}
            <FileUpload onUploadSuccess={handleUploadSuccess} />

            {/* FileList receives the files array and loading/error state */}
            <FileList
                files={files}
                isLoading={isLoading}
                errorMessage={errorMessage}
            />
        </div>
    );
};

export default App;