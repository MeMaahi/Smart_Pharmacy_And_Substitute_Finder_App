
// Find the account status, profile view, edit form, and action buttons.
const accountStatus = document.getElementById("accountStatus"); // Shows loading, signed-in, or error information.
const profileView = document.getElementById("profileView"); // Contains the read-only profile details.
const editForm = document.getElementById("editProfileForm"); // Contains fields for editing profile details.
const profileMessage = document.getElementById("profileMessage"); // Displays save and sign-out feedback.
const editButton = document.getElementById("editProfileButton"); // Opens the edit form.
const cancelButton = document.getElementById("cancelEditButton"); // Cancels editing.
const logoutButton = document.getElementById("logoutButton"); // Signs out the current account.

// Keep the current profile in memory so Cancel can restore the original values.
let currentProfile = null;

// Load the signed-in user's profile from the Phase 3 Node.js server.
async function loadAccount() {
    accountStatus.textContent = "Loading your account..."; // Show a loading message.

    try {
        // Request the current user's details using the login session cookie.
        const response = await fetch("/api/me", {
            method: "GET", // GET retrieves account details.
            credentials: "same-origin", // Send the session cookie to the Node.js server.
            cache: "no-store" // Prevent an old profile from being reused.
        });

        // Read the server response as JSON.
        const result = await response.json();

        // If the user is not logged in, send them to the login page.
        if (!response.ok) {
            window.location.replace("/login.html"); // Redirect to login.
            return; // Stop because there is no profile to display.
        }

        // Save the current profile for the edit and cancel actions.
        currentProfile = result.user || result;

        // Display the user's information safely as text.
        document.getElementById("profileName").textContent = currentProfile.name || "";
        document.getElementById("profilePhone").textContent = currentProfile.phone || "";
        document.getElementById("profileEmail").textContent = currentProfile.email || "";

        // Confirm that the profile has loaded successfully.
        accountStatus.textContent = "You are signed in to Smart Pharmacy.";

        // Show the profile details after receiving a successful response.
        profileView.hidden = false;
    } catch (error) {
        // Show an error if the request fails or the response is not valid JSON.
        accountStatus.textContent = "Could not connect to the Phase 3 server. Make sure it is running.";
        console.error("Account loading error:", error); // Log details for troubleshooting.
    }
}

// Open the edit form and fill it with the current profile information.
editButton.addEventListener("click", function () {
    if (!currentProfile) return; // Do nothing until the profile has loaded.

    document.getElementById("editName").value = currentProfile.name || ""; // Fill the name field.
    document.getElementById("editPhone").value = currentProfile.phone || ""; // Fill the phone field.
    document.getElementById("editEmail").value = currentProfile.email || ""; // Fill the email field.

    profileView.hidden = true; // Hide the read-only profile.
    editForm.hidden = false; // Show the edit form.
    profileMessage.textContent = ""; // Clear previous feedback.
});

// Cancel editing without saving any changes.
cancelButton.addEventListener("click", function () {
    editForm.reset(); // Clear the edit form fields.
    editForm.hidden = true; // Hide the edit form.
    profileView.hidden = false; // Show the original profile again.
    profileMessage.textContent = "No changes were saved."; // Explain that the changes were discarded.
});

// Validate and send updated profile details to the Node.js server.
editForm.addEventListener("submit", async function (event) {
    event.preventDefault(); // Stop the browser's normal form submission.

    // Read the edited profile values.
    const formData = {
        name: document.getElementById("editName").value.trim(),
        phone: document.getElementById("editPhone").value.trim(),
        email: document.getElementById("editEmail").value.trim()
    };

    // Check that the name is long enough.
    if (formData.name.length < 2) {
        profileMessage.textContent = "Please enter your full name.";
        return;
    }

    // Check that the phone number has exactly 10 digits.
    if (!/^[0-9]{10}$/.test(formData.phone)) {
        profileMessage.textContent = "Enter a valid 10-digit phone number.";
        return;
    }

    // Check that the email address has a basic valid format.
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(formData.email)) {
        profileMessage.textContent = "Please enter a valid email address.";
        return;
    }

    profileMessage.textContent = "Saving your changes..."; // Show progress.

    try {
        // Send the updated profile to the Node.js backend.
        const response = await fetch("/api/profile/update", {
            method: "POST", // POST asks the server to save changes.
            headers: {
                "Content-Type": "application/json" // Send the fields as JSON.
            },
            credentials: "same-origin", // Include the login session cookie.
            body: JSON.stringify(formData) // Convert the edited fields into JSON.
        });

        // Read the server's response.
        const result = await response.json();

        // Display the success or error message returned by the server.
        profileMessage.textContent = result.message || (
            response.ok ? "Profile updated successfully." : "Could not update your profile."
        );

        // Refresh the profile only if the server confirms the update.
        if (response.ok) {
            editForm.hidden = true; // Hide the edit form.
            profileView.hidden = false; // Show the profile details.
            await loadAccount(); // Fetch the latest saved profile.
        }
    } catch (error) {
        // Report a connection failure without claiming the changes were saved.
        profileMessage.textContent = "Could not connect to the Phase 3 server. Your changes were not confirmed.";
        console.error("Profile update error:", error); // Log the error for troubleshooting.
    }
});

// Sign out by asking the Node.js server to clear the login session.
logoutButton.addEventListener("click", async function () {
    logoutButton.disabled = true; // Prevent repeated clicks.
    profileMessage.textContent = "Signing out..."; // Show progress.

    try {
        // Request logout from the Phase 3 backend.
        const response = await fetch("/api/logout", {
            method: "POST", // POST performs the logout action.
            credentials: "same-origin" // Include the session cookie.
        });

        // Treat a failed response as an unsuccessful logout.
        if (!response.ok) {
            throw new Error("Logout failed");
        }

        // Return to the login page after successful logout.
        window.location.replace("/login.html");
    } catch (error) {
        // Explain that the server could not complete the logout.
        profileMessage.textContent = "Could not sign out. Check the Phase 3 server and try again.";
        logoutButton.disabled = false; // Allow the user to retry.
        console.error("Logout error:", error); // Log details for troubleshooting.
    }
});

// Load the account information as soon as the page opens.
loadAccount();
