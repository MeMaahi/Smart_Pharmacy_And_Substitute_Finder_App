
const contactForm = document.getElementById("contactForm");
const contactStatus = document.getElementById("contactStatus");

contactForm.addEventListener("submit", function (event) {
    // Stop the browser from reloading the page.
    event.preventDefault();

    // Read the form fields.
    const name = document.getElementById("contactName").value.trim();
    const email = document.getElementById("contactEmail").value.trim();
    const subject = document.getElementById("contactSubject").value.trim();
    const message = document.getElementById("contactMessage").value.trim();

    // Check that all fields contain non-whitespace text.
    if (!name || !email || !subject || !message) {
        contactStatus.textContent = "Please complete all fields.";
        return;
    }

    // This is a demonstration response, not a saved or sent message.
    contactStatus.textContent =
        "The form is valid, but message delivery has not been connected yet.";

    // Clear the form after the demonstration.
    contactForm.reset();
});
