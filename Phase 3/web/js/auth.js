/* Smart Pharmacy Phase 3 authentication code.
   This version connects to the Node.js server, not the Java server. */

// Find the login form; this is null when the current page is not the login page.
const loginForm = document.getElementById("loginForm");

// Find the signup form; this is null when the current page is not the signup page.
const signupForm = document.getElementById("signupForm");

// Process signup only when the signup form exists on the current page.
if (signupForm) {
    // Run this function when the user submits the signup form.
    signupForm.addEventListener("submit", async function (event) {
        event.preventDefault(); // Stop the page from reloading automatically.

        const message = document.getElementById("signupMessage"); // Find the signup feedback message.
        const fullName = document.getElementById("fullName").value.trim(); // Read the name and remove extra spaces.
        const phone = document.getElementById("phone").value.trim(); // Read the phone number.
        const email = document.getElementById("signupEmail").value.trim(); // Read the email address.
        const password = document.getElementById("signupPassword").value; // Read the chosen password.
        const confirmPassword = document.getElementById("confirmPassword").value; // Read the confirmation password.

        const phonePattern = /^[0-9]{10}$/; // Accept exactly 10 digits for an Indian phone number.

        // Check that the user has entered a reasonable full name.
        if (fullName.length < 2) {
            message.textContent = "Please enter your full name."; // Explain the error.
            message.className = "message error"; // Apply the error styling.
            return; // Stop the signup process.
        }

        // Check that the phone number contains exactly 10 digits.
        if (!phonePattern.test(phone)) {
            message.textContent = "Enter a valid 10-digit phone number."; // Explain the expected format.
            message.className = "message error"; // Apply the error styling.
            return; // Stop before sending the request.
        }

        // Check that the email field is not empty and has a basic valid format.
        if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
            message.textContent = "Please enter a valid email address."; // Tell the user to correct the email.
            message.className = "message error"; // Apply the error styling.
            return; // Stop the signup process.
        }

        // Require a password containing at least eight characters.
        if (password.length < 8) {
            message.textContent = "Your password must contain at least 8 characters."; // Explain the requirement.
            message.className = "message error"; // Apply the error styling.
            return; // Stop before sending the request.
        }

        // Make sure the two password entries match.
        if (password !== confirmPassword) {
            message.textContent = "The passwords do not match."; // Tell the user to check both fields.
            message.className = "message error"; // Apply the error styling.
            return; // Stop the signup process.
        }

        message.textContent = "Creating your account..."; // Show progress while the server processes the request.
        message.className = "message"; // Clear any previous success or error styling.

        try {
            // Send registration data to the Phase 3 Node.js backend.
            const response = await fetch("/api/register", {
                method: "POST", // POST sends the information in the request body.
                headers: {
                    "Content-Type": "application/json" // Tell Node.js that the request body contains JSON.
                },
                body: JSON.stringify({
                    name: fullName, // Send the user's name using the backend's expected field name.
                    phone: phone, // Send the user's phone number.
                    email: email, // Send the user's email address.
                    password: password, // Send the password for server-side hashing.
                    confirmPassword: confirmPassword // Send confirmation if the backend checks it.
                })
            });

            // Read the server response as JSON.
            const result = await response.json();

            // Display the message returned by the server, or a fallback message.
            message.textContent = result.message || (
                response.ok ? "Account created successfully." : "Registration failed."
            );

            // Use success styling for successful requests and error styling otherwise.
            message.className = response.ok ? "message success" : "message error";

            // Continue only if the server confirms registration succeeded.
            if (response.ok) {
                signupForm.reset(); // Clear the form after successful registration.

                // Redirect to the login page after a short delay.
                window.setTimeout(function () {
                    window.location.href = "/login.html";
                }, 1200);
            }
        } catch (error) {
            // Show this message if the request fails or the server response cannot be read.
            message.textContent = "Could not connect to the Phase 3 server. Make sure http://localhost:3000 is running.";
            message.className = "message error"; // Apply the error styling.

            console.error("Signup error:", error); // Print details in the browser console for troubleshooting.
        }
    });
}

// Process login only when the login form exists on the current page.
if (loginForm) {
    // Run this function when the user submits the login form.
    loginForm.addEventListener("submit", async function (event) {
        event.preventDefault(); // Stop the browser from reloading the page.

        const message = document.getElementById("loginMessage"); // Find the login feedback area.
        const email = document.getElementById("email").value.trim(); // Read the email address.
        const password = document.getElementById("password").value; // Read the password.

        // Check that both login fields contain values.
        if (!email || !password) {
            message.textContent = "Please enter your email and password."; // Explain which information is missing.
            message.className = "message error"; // Apply the error styling.
            return; // Stop before contacting the server.
        }

        message.textContent = "Checking your details..."; // Show progress while login is checked.
        message.className = "message"; // Clear any previous message styling.

        try {
            // Send the login request to the Phase 3 Node.js backend.
            const response = await fetch("/api/login", {
                method: "POST", // Use POST to send credentials in the request body.
                headers: {
                    "Content-Type": "application/json" // Tell Node.js that the request body contains JSON.
                },
                body: JSON.stringify({
                    email: email, // Send the email address.
                    password: password // Send the password for server-side verification.
                })
            });

            // Read the server's JSON response.
            const result = await response.json();

            // Display the server's message or a fallback message.
            message.textContent = result.message || (
                response.ok ? "Login successful." : "Login failed."
            );

            // Apply success or error styling according to the response.
            message.className = response.ok ? "message success" : "message error";

            // Redirect only when the server confirms that login succeeded.
            if (response.ok) {
                window.setTimeout(function () {
                    window.location.href = "/home.html"; // Open the home page after successful login.
                }, 500);
            }
        } catch (error) {
            // Display an error if the Node.js server cannot be reached.
            message.textContent = "Could not connect to the Phase 3 server. Make sure http://localhost:3000 is running.";
            message.className = "message error"; // Apply the error styling.

            console.error("Login error:", error); // Print details in the browser console for troubleshooting.
        }
    });
}
