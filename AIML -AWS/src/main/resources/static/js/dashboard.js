document.addEventListener("DOMContentLoaded", () => {
    const fileInput = document.getElementById("csvFileInput");
    const dropzone = document.getElementById("uploadDropzone");
    const selectedFileLabel = document.getElementById("selectedFileName");
    const uploadForm = document.getElementById("csvUploadForm");
    const uploadBtn = document.getElementById("uploadBtn");
    const clientAlert = document.getElementById("clientValidationAlert");
    const clientAlertText = document.getElementById("clientValidationText");

    if (!fileInput || !uploadForm) {
        return;
    }

    const showClientError = (message) => {
        if (!clientAlert || !clientAlertText) return;
        clientAlertText.textContent = message;
        clientAlert.classList.remove("d-none");
    };

    const clearClientError = () => {
        if (!clientAlert) return;
        clientAlert.classList.add("d-none");
    };

    const updateFileLabel = (file) => {
        if (!selectedFileLabel) return;
        if (file) {
            const sizeKb = (file.size / 1024).toFixed(1);
            selectedFileLabel.textContent = `${file.name} (${sizeKb} KB)`;
            selectedFileLabel.classList.remove("text-muted");
            selectedFileLabel.classList.add("text-primary", "fw-semibold");
        } else {
            selectedFileLabel.textContent = "No CSV file selected yet";
            selectedFileLabel.classList.remove("text-primary", "fw-semibold");
            selectedFileLabel.classList.add("text-muted");
        }
    };

    const isCsvFile = (file) => {
        return file && file.name && file.name.toLowerCase().endsWith(".csv");
    };

    fileInput.addEventListener("change", () => {
        clearClientError();
        const file = fileInput.files[0];
        if (file && !isCsvFile(file)) {
            showClientError("Only .csv files are accepted. Please select a valid CSV file.");
            fileInput.value = "";
            updateFileLabel(null);
            return;
        }
        updateFileLabel(file);
    });

    if (dropzone) {
        dropzone.addEventListener("click", () => fileInput.click());

        dropzone.addEventListener("dragover", (event) => {
            event.preventDefault();
            dropzone.classList.add("dragover");
        });

        dropzone.addEventListener("dragleave", () => {
            dropzone.classList.remove("dragover");
        });

        dropzone.addEventListener("drop", (event) => {
            event.preventDefault();
            dropzone.classList.remove("dragover");
            clearClientError();

            const files = event.dataTransfer.files;
            if (!files || files.length === 0) return;

            const droppedFile = files[0];
            if (!isCsvFile(droppedFile)) {
                showClientError("Invalid file type. Only .csv files are allowed.");
                return;
            }

            const dataTransfer = new DataTransfer();
            dataTransfer.items.add(droppedFile);
            fileInput.files = dataTransfer.files;
            updateFileLabel(droppedFile);
        });
    }

    uploadForm.addEventListener("submit", (event) => {
        clearClientError();
        const file = fileInput.files[0];
        if (!file) {
            event.preventDefault();
            showClientError("Please choose a CSV file before clicking Upload.");
            return;
        }
        if (!isCsvFile(file)) {
            event.preventDefault();
            showClientError("Invalid file format. Only .csv files are accepted.");
            return;
        }
        if (uploadBtn) {
            uploadBtn.disabled = true;
            uploadBtn.innerHTML = '<span class="spinner-border spinner-border-sm me-2" role="status" aria-hidden="true"></span>Importing...';
        }
    });
});
