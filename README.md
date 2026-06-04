🛒 Point-of-Sale (POS) Application
A full-featured desktop Point-of-Sale system built in Java and JavaFX, currently deployed in a real family-owned retail environment.

📌 Overview
This POS application manages the complete retail transaction lifecycle — from user authentication and barcode scanning to tax calculation, payment processing, and ESC/POS thermal receipt printing. Built with Java and JavaFX, it uses a local SQLite database and is actively running in a live retail store.

✨ Features
🔐 Authentication

Login and Sign Up screens built with JavaFX
Credentials stored and validated against a local SQLite login_info table
On successful login or sign up, the POS screen launches and the login window closes

🛒 Cart & Transactions (POSApp.java)

Barcode-based item lookup against the products table
Cart management with item quantities and per-item totals
Tax calculation on taxable items
Payment processing — tracks payment method, amount paid, and change given
Full order saved to orders and order_items tables on checkout

🖨️ Receipt Printing (TestPrinter.java)

Prints formatted receipts directly to a USB ESC/POS thermal printer via raw lp command
Receipt includes: store name, date/time, itemized list with quantities and prices, subtotal, tax, total, amount paid, and change
Reprint last receipt — stores the last receipt in memory and can resend it to the printer on demand
ESC/POS commands used for: printer init, dark print mode, center alignment, paper feed, and auto-cut

🗃️ Product Management (Item.java)

Add new products with barcode, name, quantity, price, and taxable flag
Look up items by barcode (findByBarcode)
Update existing product details (updateItem) with input validation
Delete products by barcode (deleteItem)
Compute item total price (price × quantity)

🗄️ Database (Database.java)

SQLite database stored at database/pos.db, auto-created on first run
Four tables initialized automatically on startup:

products — inventory with barcode, name, quantity, price, taxable flag
orders — completed transactions with total, tax, payment method, amount paid, change, and timestamp
order_items — line items linked to each order via foreign key
login_info — stored usernames and passwords




🛠️ Tech Stack
LayerTechnologyLanguageJavaUI FrameworkJavaFXDatabaseSQLite (via JDBC)Build ToolMaven (pom.xml)Receipt PrintingESC/POS over USB (lp raw command)IDEIntelliJ IDEA

📁 Project Structure
Point_of_Sale_Application/
├── src/main/java/
│   ├── Main.java           # App entry point — initializes DB, launches Login
│   ├── Login.java          # Login & Sign Up UI and authentication logic
│   ├── POSApp.java         # Main POS interface — cart, checkout, payment
│   ├── Item.java           # Product model + CRUD operations (add, find, update, delete)
│   ├── Database.java       # DB connection, schema init, order saving
│   └── TestPrinter.java    # ESC/POS thermal receipt printing + reprint
├── database/
│   └── pos.db              # SQLite database (auto-created on first run)
├── target/                 # Maven compiled output
└── pom.xml                 # Maven project configuration

🚀 Getting Started
Prerequisites

Java 17+
Maven
JavaFX SDK
USB ESC/POS thermal receipt printer (optional — app runs without it)

Installation
bash# Clone the repository
git clone https://github.com/juovani/Point_of_Sale_Application.git
cd Point_of_Sale_Application

# Build with Maven
mvn clean install

# Run the application
mvn javafx:run
The database and all tables are created automatically on first launch at database/pos.db.
First Run

The login screen will appear
Click Sign Up to create your first user account
You will be taken directly into the POS interface


🖨️ Printer Setup
The app prints to a USB thermal printer configured as _USB_Receipt_Printer on the system. To use receipt printing:

Connect a USB ESC/POS thermal printer
Ensure it is registered on your system with the printer name _USB_Receipt_Printer
On macOS/Linux, the lp command is used to send raw ESC/POS bytes directly to the printer


🏪 Real-World Deployment
This is not just an academic project — it is actively deployed and in use at a family-owned retail business, replacing a manual checkout process and providing reliable inventory and sales tracking.

👤 Author
Juovani Kirlos

GitHub: @juovani
Email: juovanikirlos@gmail.com
LinkedIn: linkedin.com/in/juovanikirlos


📄 License
This project is open source and available under the MIT License.
