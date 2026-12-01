# Hotel Reservation System (Java Swing + Supabase)

An event-driven desktop application for managing hotel **rooms**, **guests** and **bookings**
(check-in, check-out, cancellations and receipts). Built for **PROG209 Event Driven Programming**,
Limkokwing University of Creative Technology, Sierra Leone.

![License: MIT](https://img.shields.io/badge/License-MIT-green.svg)

---

## Features
- Staff login with hashed passwords (SHA-256) and a 3-attempt limit
- **Dashboard**: live totals for rooms, availability, guests, active bookings and revenue
- **Rooms**: add, edit, delete and search rooms, with status, type, price and amenities
- **Guests**: register guests, with live input validation (phone, email, ID)
- **Bookings**: book available rooms, detect date clashes, calculate totals automatically, check in, check out, cancel and print a receipt
- Instant search on every screen
- Accessibility: screen-reader names and descriptions, keyboard shortcuts, high-contrast mode, adjustable text size
- Translatable interface (English and French included)

## Tech stack
| Layer | Technology |
|---|---|
| GUI | Java Swing (JDK 17+) |
| Database | Supabase (hosted PostgreSQL) via JDBC (`org.postgresql` driver) |
| Build | Maven |

## Setup

### 1. Install the requirements
- **JDK 17 or newer**: https://adoptium.net
- **A free Supabase account**: https://supabase.com. Create a **New project** and write down the **database password** you choose. You'll need it in step 3.
- An internet connection while the app is running, because the database is hosted in the cloud.
- **Maven**, or an IDE with Maven built in (IntelliJ IDEA, NetBeans, Eclipse, or VS Code with the Java Extension Pack).

### 2. Create the database
In your Supabase project, open the **SQL Editor** and click **New query**. Paste in the contents of `sql/schema.sql` and click **Run**.
This creates the tables, turns on Row Level Security and adds some sample data.
Re-running the script resets all data.

### 3. Configure the connection
1. In Supabase, click **Connect** at the top of the project page and choose **Session pooler**. This works on every network; the "Direct connection" option needs IPv6.
2. Copy `db.properties.example` to `db.properties` in the project folder and fill in the host, user and password:
```
db.url=jdbc:postgresql://aws-0-eu-west-2.pooler.supabase.com:5432/postgres?sslmode=require
db.user=postgres.abcdefghijklmnop
db.password=YourDatabasePassword
```
`db.properties` is listed in `.gitignore`, so your password is never uploaded to GitHub.

### 4. Run the app
**From an IDE:** open the project folder as a Maven project and run `com.hotel.Main`.

**From the command line:**
```bash
mvn clean package
java -jar target/hotel-reservation-system-1.0.0-jar-with-dependencies.jar
```

### 5. Log in
| Username | Password | Role |
|---|---|---|
| admin | admin123 | Manager |
| reception | desk123 | Receptionist |

## Usage
1. **Rooms tab**: fill in the form and press **Add**. Click a row to edit it, then press **Update** or **Delete**.
2. **Guests tab**: register a guest. Invalid fields get a red border as you type.
3. **Bookings tab**: choose a guest and an available room, then pick the dates. The total is calculated automatically. Press **Add**.
   Select a booking to **Check in**, **Check out**, **Cancel booking** or print a **Receipt**.
4. Type in the **Search** box on any tab to filter records instantly. Double-click a row to see its details.

### Keyboard shortcuts
| Keys | Action |
|---|---|
| Alt+1 … Alt+4 | Switch tabs |
| F5 | Refresh the current tab |
| Ctrl+H | Turn high-contrast mode on or off |
| Ctrl+= / Ctrl+- / Ctrl+0 | Make text larger / smaller / reset it |
| Alt+A / U / D / L | Add / Update / Delete / Clear |
| Alt+S | Go to the search box |
| F1 | Show the shortcut list |
| Ctrl+Q | Exit |

## Project structure
```
src/main/java/com/hotel/
├── Main.java                 Entry point (starts on the Event Dispatch Thread)
├── db/DBConnection.java      JDBC connection factory
├── model/                    Person (abstract) → Guest, Staff; Room; Booking; Identifiable
├── dao/                      GenericDAO<T> → AbstractDAO<T> → RoomDAO, GuestDAO, BookingDAO, StaffDAO
├── view/                     MainFrame, LoginDialog, DashboardPanel,
│   │                         BasePanel<T> (abstract) → RoomPanel, GuestPanel, BookingPanel
│   └── components/           StyledButton, ValidatedTextField, StatCard (custom Swing components)
└── util/                     Theme, A11y, Messages (i18n), Security
src/main/resources/           messages*.properties (translations)
sql/schema.sql                Database schema and sample data
```

## How the brief's requirements are met
| Requirement | Where |
|---|---|
| **Swing components (6+)** | JButton, JTextField, JPasswordField, JComboBox, JCheckBox, JRadioButton, JList, JTable, JSpinner, JTabbedPane, JMenuBar, JCheckBoxMenuItem, JTextArea, JOptionPane |
| **Event listeners** | ActionListener (buttons, menus), MouseListener (double-click a row, button hover), KeyListener (live search), ItemListener (room type → suggested price, show password, high contrast), ListSelectionListener (table and room list), ChangeListener (date spinners, tab switch), DocumentListener (live validation), WindowListener (confirm on exit) |
| **Layout managers** | BorderLayout (frame and panels), GridBagLayout (forms and login), GridLayout (dashboard tiles and action buttons), FlowLayout (search bar, radio groups) |
| **Inheritance** | `Person` → `Guest`, `Staff`; `BasePanel<T>` → `RoomPanel`, `GuestPanel`, `BookingPanel`; `AbstractDAO<T>` → 4 DAOs; `JButton` → `StyledButton`; `JTextField` → `ValidatedTextField`; `JPanel` → `StatCard` |
| **Polymorphism** | Overridden `getRole()`/`getDisplayName()`, `paintComponent()`, `refresh()` (called through the `Refreshable` interface), `showDetails()` (receipt and guest profile), `readForm()`/`fillForm()` |
| **Accessibility** | `AccessibleContext` names and descriptions on every field, `setLabelFor`, mnemonics, accelerators, a focus ring, high contrast, text scaling |
| **Data persistence** | Supabase (PostgreSQL) through JDBC and `PreparedStatement`: full create, read, update and delete, plus case-insensitive search |
| **DPG alignment** | MIT license, open standards, accessibility, translatable text, modular layers, no vendor lock-in |

## Digital Public Good (DPG) alignment
- **Open source:** released under the MIT License.
- **Open data and standards:** a plain SQL schema, with no proprietary formats.
- **Inclusive:** screen-reader support, keyboard-only operation, high-contrast mode and larger text. All interface text sits in resource bundles so it can be translated (for example into Krio). Nationality can be typed freely.
- **Privacy and security:** passwords are hashed, and every query is parameterised to prevent SQL injection.
- **Scalable:** a layered design (model, DAO, view). To add a new module, write one model, one DAO extending `AbstractDAO`, and one panel extending `BasePanel`.

## Contributing
1. Fork the repo and create a branch: `git checkout -b feature/your-feature`
2. Commit your changes: `git commit -m "Add your feature"`
3. Push the branch and open a pull request that links the related issue.

## License
[MIT](LICENSE)
