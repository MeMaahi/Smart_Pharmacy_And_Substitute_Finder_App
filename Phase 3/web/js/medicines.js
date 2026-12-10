
/*
 * Smart Pharmacy - Medicine search.
 * Loads demonstration records from a JSON file and displays matches.
 */

// Find the medicine search form in medicines.html.
const medicineSearchForm =
    document.getElementById("medicineSearchForm");

// Find the search input.
const medicineQuery =
    document.getElementById("medicineQuery");

// Find the area where status messages are displayed.
const medicineStatus =
    document.getElementById("medicineStatus");

// Find the area where medicine cards will appear.
const medicineResults =
    document.getElementById("medicineResults");

// Find the result count.
const resultCount =
    document.getElementById("resultCount");

// Store the loaded medicine records here.
let medicines = [];


// Load the JSON file when the page starts.
async function loadMedicines() {

    // Tell the user that the records are being loaded.
    medicineStatus.textContent = "Loading medicine information...";

    try {

        // Request the medicine data file from the web server.
        const response = await fetch("data/medicines.json");

        // Stop if the server could not provide the file successfully.
        if (!response.ok) {
            throw new Error("Could not load the medicine data file.");
        }

        // Convert the JSON response into JavaScript data.
        medicines = await response.json();

        // Check that the loaded data is a list.
        if (!Array.isArray(medicines)) {
            throw new Error("The medicine data must be a JSON list.");
        }

        // Read a search term passed from the home page, if present.
        const searchParameters = new URLSearchParams(window.location.search);

        // Get the value of the URL parameter named "search".
        const initialSearch = searchParameters.get("search") || "";

        // Place that term in the search field.
        medicineQuery.value = initialSearch;

        // Display all records, or only those matching the URL search.
        displayMedicines(initialSearch);

        // Explain how many records were loaded.
        medicineStatus.textContent =
            "Medicine information loaded successfully.";

        // Apply the normal message styling.
        medicineStatus.className = "message success";

    } catch (error) {

        // Log technical details for debugging.
        console.error("Medicine data error:", error);

        // Display a helpful message in the page.
        medicineStatus.textContent =
            "Medicine data could not be loaded. Check that the website is running through a local web server and that data/medicines.json exists.";

        // Apply the error styling.
        medicineStatus.className = "message error";

        // Make the result count clear.
        resultCount.textContent = "0 results";
    }
}


// Find and display medicines matching the supplied search term.
function displayMedicines(searchTerm) {

    // Convert the term to lowercase and remove surrounding spaces.
    const query = searchTerm.trim().toLowerCase();

    // Keep records whose name, composition, category, or strength matches.
    const matchingMedicines = medicines.filter(function (medicine) {

        // Build searchable text from the medicine's main fields.
        const searchableText = [
            medicine.name,
            medicine.composition,
            medicine.category,
            medicine.strength
        ].join(" ").toLowerCase();

        // Return true when the text contains the search term.
        return searchableText.includes(query);
    });

    // Remove the cards from the previous search.
    medicineResults.replaceChildren();

    // Update the result count.
    resultCount.textContent =
        matchingMedicines.length +
        (matchingMedicines.length === 1 ? " result" : " results");

    // Show a message if nothing matched.
    if (matchingMedicines.length === 0) {

        // Create a container for the no-results message.
        const emptyMessage = document.createElement("div");

        // Apply the matching CSS class.
        emptyMessage.className = "empty-results";

        // Set the message as text rather than HTML.
        emptyMessage.textContent =
            "No matching medicines found. Try another medicine name or composition.";

        // Add the message to the results area.
        medicineResults.appendChild(emptyMessage);

        // Stop because there are no cards to display.
        return;
    }

    // Create a card for each matching medicine.
    matchingMedicines.forEach(function (medicine) {

        // Create the outer card element.
        const card = document.createElement("article");

        // Apply the card's CSS class.
        card.className = "medicine-card";

        // Create a header for the medicine name and strength.
        const header = document.createElement("div");

        // Apply the header's CSS class.
        header.className = "medicine-card-header";

        // Create the medicine name heading.
        const name = document.createElement("h3");

        // Add the medicine name safely as text.
        name.textContent = medicine.name;

        // Create a label for the strength.
        const strength = document.createElement("span");

        // Apply the strength styling.
        strength.className = "medicine-strength";

        // Display the strength as text.
        strength.textContent = medicine.strength;

        // Put the name and strength inside the card header.
        header.append(name, strength);

        // Add the header to the card.
        card.appendChild(header);

        // Display the category.
        addDetail(card, "Category", medicine.category, "medicine-category");

        // Display the composition.
        addDetail(card, "Composition", medicine.composition);

        // Display the general information.
        addDetail(card, "General information", medicine.description);

        // Create the alternatives section.
        addDetail(
            card,
            "Alternative information",
            medicine.alternatives.join(" ")
        );

        // Create the safety note section.
        addDetail(
            card,
            "Safety note",
            medicine.safetyNote,
            "medicine-safety"
        );

        // Add the completed card to the results area.
        medicineResults.appendChild(card);
    });
}


// Create one labelled detail section inside a medicine card.
function addDetail(card, labelText, detailText, extraClass = "") {

    // Create a container for the detail.
    const detail = document.createElement("div");

    // Apply the shared detail styling.
    detail.className = "medicine-detail";

    // Add an optional extra style when one is supplied.
    if (extraClass) {
        detail.classList.add(extraClass);
    }

    // Create the label for the detail.
    const label = document.createElement("strong");

    // Set the label's text.
    label.textContent = labelText;

    // Create a paragraph for the detail's value.
    const value = document.createElement("p");

    // Display the value safely as text.
    value.textContent = detailText;

    // Add the label and value to the detail section.
    detail.append(label, value);

    // Add the detail section to the medicine card.
    card.appendChild(detail);
}


// Listen for a new search.
medicineSearchForm.addEventListener("submit", function (event) {

    // Stop the page from reloading.
    event.preventDefault();

    // Search the loaded records.
    displayMedicines(medicineQuery.value);

    // Update the status message.
    medicineStatus.textContent = "Search completed.";

    // Use the standard message style.
    medicineStatus.className = "message";
});


// Read a URL search term and load the medicine records.
loadMedicines();
