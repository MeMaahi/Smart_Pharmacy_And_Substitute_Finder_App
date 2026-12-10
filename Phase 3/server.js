
const express = require("express");
const session = require("express-session");
const fs = require("fs");
const path = require("path");
const crypto = require("crypto");

const app = express();
const PORT = 3000;

// Locate the Phase 3 files and JSON database.
const WEB_DIR = path.join(__dirname, "web");
const DATA_DIR = path.join(__dirname, "data");
const USERS_FILE = path.join(DATA_DIR, "users.json");

// Create the data folder and JSON file if they do not exist.
fs.mkdirSync(DATA_DIR, { recursive: true });

if (!fs.existsSync(USERS_FILE)) {
    fs.writeFileSync(
        USERS_FILE,
        JSON.stringify({ users: [] }, null, 2),
        "utf8"
    );
}

// Read JSON data from incoming form requests.
app.use(express.json());
app.use(express.urlencoded({ extended: false }));

// Maintain a login session in the browser.
app.use(session({
    secret: process.env.SESSION_SECRET || crypto.randomBytes(32).toString("hex"),
    resave: false,
    saveUninitialized: false,
    cookie: {
        httpOnly: true,
        sameSite: "lax",
        secure: false,
        maxAge: 30 * 60 * 1000
    }
}));

// Read the users file.
function readUsers() {
    const data = JSON.parse(fs.readFileSync(USERS_FILE, "utf8"));
    return Array.isArray(data.users) ? data.users : [];
}

// Save the updated users list to the real JSON file.
function saveUsers(users) {
    fs.writeFileSync(
        USERS_FILE,
        JSON.stringify({ users }, null, 2),
        "utf8"
    );
}

// Hash passwords instead of saving plain-text passwords.
function hashPassword(password, salt = crypto.randomBytes(16).toString("hex")) {
    const hash = crypto.scryptSync(password, salt, 64).toString("hex");
    return { salt, hash };
}

// Compare a supplied password with the saved password hash.
function verifyPassword(password, salt, savedHash) {
    const calculated = crypto.scryptSync(password, salt, 64);
    const saved = Buffer.from(savedHash, "hex");

    return saved.length === calculated.length &&
        crypto.timingSafeEqual(calculated, saved);
}

// Validate registration details on the server.
app.post("/api/register", (req, res) => {
    const name = String(req.body.name || "").trim();
    const phone = String(req.body.phone || "").trim();
    const email = String(req.body.email || "").trim().toLowerCase();
    const password = String(req.body.password || "");

    if (!name || !phone || !email || !password) {
        return res.status(400).json({
            message: "Please fill in every field."
        });
    }

    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
        return res.status(400).json({
            message: "Enter a valid email address."
        });
    }

    if (!/^[0-9]{10}$/.test(phone)) {
        return res.status(400).json({
            message: "Enter a 10-digit phone number."
        });
    }

    if (password.length < 8) {
        return res.status(400).json({
            message: "Password must contain at least 8 characters."
        });
    }

    try {
        const users = readUsers();

        if (users.some(user => user.email === email)) {
            return res.status(409).json({
                message: "This email is already registered."
            });
        }

        const { salt, hash } = hashPassword(password);

        const newUser = {
            id: crypto.randomUUID(),
            name,
            phone,
            email,
            passwordSalt: salt,
            passwordHash: hash,
            createdAt: new Date().toISOString()
        };

        users.push(newUser);
        saveUsers(users);

        return res.status(201).json({
            message: "Registration successful. You can now log in."
        });
    } catch (error) {
        console.error("Registration error:", error);
        return res.status(500).json({
            message: "Could not save your details."
        });
    }
});

// Check login credentials against the JSON file.
app.post("/api/login", (req, res) => {
    const email = String(req.body.email || "").trim().toLowerCase();
    const password = String(req.body.password || "");

    try {
        const users = readUsers();
        const user = users.find(item => item.email === email);

        if (
            !user ||
            !verifyPassword(
                password,
                user.passwordSalt,
                user.passwordHash
            )
        ) {
            return res.status(401).json({
                message: "Incorrect email or password."
            });
        }

        req.session.userId = user.id;

        return res.json({
            message: "Login successful.",
            user: {
                name: user.name,
                phone: user.phone,
                email: user.email
            }
        });
    } catch (error) {
        console.error("Login error:", error);
        return res.status(500).json({
            message: "Could not complete login."
        });
    }
});

// Return basic details for the logged-in user.
app.get("/api/me", (req, res) => {
    if (!req.session.userId) {
        return res.status(401).json({
            message: "Please log in first."
        });
    }

    const user = readUsers().find(
        item => item.id === req.session.userId
    );

    if (!user) {
        req.session.destroy(() => {});
        return res.status(401).json({
            message: "Please log in again."
        });
    }

    res.json({
        name: user.name,
        phone: user.phone,
        email: user.email
    });
});

// Clear the login session.
app.post("/api/logout", (req, res) => {
    req.session.destroy(error => {
        if (error) {
            return res.status(500).json({
                message: "Could not log out."
            });
        }

        res.clearCookie("connect.sid");
        res.json({ message: "Logged out successfully." });
    });
});


// Update the profile details of the currently logged-in user.
app.post("/api/profile/update", (req, res) => {
    // Check that the user has an active login session.
    if (!req.session.userId) {
        return res.status(401).json({
            message: "Please log in first."
        });
    }

    // Read and clean the updated profile details from the request.
    const name = String(req.body.name || "").trim();
    const phone = String(req.body.phone || "").trim();
    const email = String(req.body.email || "").trim().toLowerCase();

    // Check that the name is valid.
    if (name.length < 2 || name.length > 80) {
        return res.status(400).json({
            message: "Please enter a name between 2 and 80 characters."
        });
    }

    // Check that the phone number contains exactly 10 digits.
    if (!/^[0-9]{10}$/.test(phone)) {
        return res.status(400).json({
            message: "Enter a valid 10-digit phone number."
        });
    }

    // Check that the email address has a basic valid format.
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
        return res.status(400).json({
            message: "Please enter a valid email address."
        });
    }

    try {
        // Load all registered users from the JSON file.
        const users = readUsers();

        // Find the account belonging to the current session.
        const userIndex = users.findIndex(
            user => user.id === req.session.userId
        );

        // Stop if the session refers to an account that no longer exists.
        if (userIndex === -1) {
            return res.status(401).json({
                message: "Account not found. Please log in again."
            });
        }

        // Prevent the user from taking another account's email address.
        const emailAlreadyUsed = users.some(
            user => user.email === email && user.id !== req.session.userId
        );

        // Reject the update if another account already uses this email.
        if (emailAlreadyUsed) {
            return res.status(409).json({
                message: "This email is already used by another account."
            });
        }

        // Update only the profile fields and retain the existing password hash.
        users[userIndex].name = name;
        users[userIndex].phone = phone;
        users[userIndex].email = email;

        // Save the updated user list to Phase 3/data/users.json.
        saveUsers(users);

        // Tell the browser that the changes were saved successfully.
        return res.json({
            message: "Profile updated successfully.",
            user: { name, phone, email }
        });
    } catch (error) {
        // Log technical details in the terminal for troubleshooting.
        console.error("Profile update error:", error);

        // Return a safe error message to the browser.
        return res.status(500).json({
            message: "Could not save your profile changes."
        });
    }
});


// Serve Phase 3 HTML, CSS, JavaScript and JSON files.
app.use(express.static(WEB_DIR));
app.use("/css", express.static(path.join(__dirname, "css")));
app.use("/js", express.static(path.join(__dirname, "js")));
app.use("/data", express.static(DATA_DIR));

// Start the Phase 3 server.
app.listen(PORT, () => {
    console.log(`Phase 3 is running at http://localhost:${PORT}`);
});
