
/*
 * Smart Pharmacy - Home page interactions.
 * This file handles the search form on home.html.
 */

// Find the home page search form.
const homeSearchForm = document.getElementById("homeSearchForm");

// Only run this code when the search form exists.
if (homeSearchForm) {

    // Listen for the user submitting the search.
    homeSearchForm.addEventListener("submit", function (event) {

        // Prevent a normal form submission and page reload.
        event.preventDefault();

        // Read the medicine name and remove extra spaces.
        const medicineName =
            document.getElementById("medicineSearch").value.trim();

        // Find the message area beneath the search box.
        const message =
            document.getElementById("homeSearchMessage");

        // Do not continue if the field is empty.
        if (!medicineName) {
            message.textContent = "Please enter a medicine name.";
            message.className = "message error";
            return;
        }

        // Move to the medicine page and pass the search term in the URL.
        window.location.href =
            "medicines.html?search=" + encodeURIComponent(medicineName);
    });
}
