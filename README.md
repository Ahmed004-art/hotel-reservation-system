# Serene Stay: Hotel Reservation System

A modern, event-driven **Java Swing** desktop application for managing a hotel's **rooms**, **guests** and **bookings**, with all data stored in a **Supabase** (PostgreSQL) cloud database.

It was built for **PROG209 Event Driven Programming** at Limkokwing University of Creative Technology, Sierra Leone. The project brief is *Interactive Event-Driven Systems with Java Swing*, and the chosen domain is the **Hotel Reservation System**.

![License: MIT](https://img.shields.io/badge/License-MIT-green.svg) ![Java 17](https://img.shields.io/badge/Java-17-orange.svg) ![Swing](https://img.shields.io/badge/GUI-Swing%20%2B%20FlatLaf-blue.svg) ![Supabase](https://img.shields.io/badge/Database-Supabase-3ECF8E.svg)

![Dashboard](docs/screenshots/02-dashboard.png)

---

## Features
| Area | What it does |
|---|---|
| **Login** | Staff sign-in against hashed passwords (SHA-256), with a "show password" option. A wrong password shakes the form, and the app closes after 3 failed attempts. |
| **Dashboard** | Four statistic cards whose numbers count up when the page loads, an animated room-occupancy ring, a revenue-by-room-type bar chart, and a list of recent bookings. |
| **Rooms** | Add, edit and delete rooms. Browse them as **animated cards** or as a **table**, and filter by status or search text. Choosing a room type suggests a price. |
| **Guests** | Register guests in a form laid out like the lecture examples (name, phone, email, ID, **gender radio buttons**, nationality). Fields are checked **as you type**, and double-clicking a guest opens their profile. |
| **Bookings** | Book available rooms with an optional **breakfast extra**. The total updates as you change the dates and extras. Double bookings are blocked. You can **check in, check out, cancel, delete** and **print receipts**, and filter by status. |
| **Modern UI** | FlatLaf look and feel with the Inter font, plus the animations listed in the next section. |
| **Accessibility** | Screen-reader names and descriptions, **keyboard shortcuts**, **dark mode** with an animated switch, and an **adjustable text size**. |

## Animations
The motion design is deliberately **subtle and purposeful**: short, eased transitions that guide the eye, like the motion in modern professional software. Everything runs on `javax.swing.Timer` (through the `Animator` engine), so every frame is drawn safely on the Event Dispatch Thread.

| Animation | Purpose |
|---|---|
| **Splash screen**: the logo, title and tagline fade in one after another over a thin progress bar, while the app **really connects to Supabase** | Start-up feedback |
| **Fade-and-slide page transitions**, and a **sidebar highlight** that glides to the selected item | Navigation context |
| **New-row highlight**: a record you have just added or edited gets a soft accent tint that fades out | Shows exactly what changed |
| **Staggered fade-in** of table rows and room cards when data loads | Smooth data loading |
| **Count-up numbers**, an **occupancy ring** sweep and **growing bars** | Draws attention to key figures |
| **Loading spinner inside the Sign-in button**, a short **shake** on a wrong password, and a slim **loading bar** for database work | System status |
| **Hover** colour fades, a soft **click ripple**, and **cards that lift** with a deeper shadow | Interaction feedback |
| **Live total** that eases to its new value | Price changes stay readable |
| **Toast notifications** that slide in and fade out | Unobtrusive confirmations |
| **Status badge** with a gentle pulse; it turns red when the database is unreachable | Connection status |
| **Light/dark cross-fade**, and smooth text resizing | Accessibility |

![Splash screen](docs/screenshots/00-splash.png)

## Screenshots
| | |
|---|---|
| ![Login](docs/screenshots/01-login.png) **Login** | ![Rooms](docs/screenshots/03-rooms-grid.png) **Rooms: card view** |
| ![Room edit](docs/screenshots/04-rooms-edit.png) **Editing a room** | ![Rooms table](docs/screenshots/05-rooms-table.png) **Rooms: table view** |
| ![Validation](docs/screenshots/06-guests-validation.png) **Live validation** | ![Guests](docs/screenshots/07-guests-edit.png) **Guests** |
| ![Bookings](docs/screenshots/08-bookings.png) **Bookings + toast** | ![Receipt](docs/screenshots/09-receipt.png) **Printable receipt** |
| ![Dark dashboard](docs/screenshots/10-dashboard-dark.png) **Dark mode** | ![Dark bookings](docs/screenshots/11-bookings-dark.png) **Dark mode: bookings** |

---

## Setup

### 1. Requirements
- **JDK 17 or newer.** IntelliJ can download one for you: go to *File → Project Structure → SDK → Add SDK → Download JDK*.
- **IntelliJ IDEA** (the free Community edition is fine). Maven is built in.
- A free **Supabase** account (https://supabase.com) and an internet connection.

### 2. Create the database in Supabase
1. Create a **New project** and save the **database password**.
2. Open **SQL Editor**, click **New query**, paste in all of [`sql/schema.sql`](sql/schema.sql), and click **Run**. This creates the 4 tables, turns on Row Level Security and loads sample data. Running it again resets all data.

### 3. Connect the app
1. In Supabase, click **Connect** at the top of the page and choose **Session pooler**. (The "Direct connection" option needs IPv6, which most home networks don't have.)
2. Copy `db.properties.example` to **`db.properties`** in the project folder and fill it in:
```properties
db.url=jdbc:postgresql://aws-1-eu-west-1.pooler.supabase.com:5432/postgres?sslmode=require
db.user=postgres.YOUR_PROJECT_REF
db.password=YOUR_DATABASE_PASSWORD
```
> ⚠️ The user name **must** start with `postgres.` followed by your project reference, for example `postgres.abcdefghijklmnop`. If you use only the project reference, the login fails.
> `db.properties` is listed in `.gitignore`, so your password is never uploaded to GitHub.

### 4. Run
- **IntelliJ:** open the folder (*File → Open*), wait for Maven to finish loading, then run `src/main/java/com/hotel/Main.java` with the green ▶.
- **Command line:**
```bash
mvn clean package
java -jar target/hotel-reservation-system-1.0.0-jar-with-dependencies.jar
```
Log in with **admin / admin123** (Manager) or **reception / desk123** (Receptionist).

### Troubleshooting
| Problem | Fix |
|---|---|
| "Cannot connect to the database" | Check `db.properties`: the URL must start with `jdbc:postgresql://`, and the user must start with `postgres.`. Also check your internet connection. |
| "password authentication failed" | Reset the password in Supabase (*Project Settings → Database*) and update `db.properties`. |
| "Connection timed out" | Use the **Session pooler** host, not the direct connection. |
| Worked before but now fails | Free Supabase projects pause after a week with no activity. Open the dashboard and click **Restore**. |
| Red errors in IntelliJ | Right-click `pom.xml` and choose *Maven → Reload project*. Check that the SDK is set to 17 or newer. |

---

## Usage
- **Rooms:** fill in the form and click **Add room**. Click a card or a table row to edit it, then click **Update** or **Delete**. The grid and list buttons switch between views.
- **Guests:** fill in the form and click **Register**. A field turns red while its value is invalid. Double-click a row to see the guest's profile.
- **Bookings:** choose a guest, a room and the dates. The total updates as you go. Click **Book room**. Select a booking to **Check in**, **Check out**, **Cancel** it or print a **Receipt** (you can also double-click the row). The chips above the table filter by status.

### Keyboard shortcuts
| Keys | Action |
|---|---|
| Ctrl+1 … Ctrl+4 | Dashboard / Rooms / Guests / Bookings |
| F5 | Refresh the current page |
| Ctrl+D | Switch between dark and light mode |
| Ctrl+= / Ctrl+- | Make text larger / smaller |
| Alt + underlined letter | Jump to a form field (for example Alt+F for Full Name) |
| Enter | Sign in (on the login screen) |
| Ctrl+Q | Exit |

---

## Project structure
```
src/main/java/com/hotel/
├── Main.java               Entry point - builds the login window (lecture style)
├── db/DBConnection.java    Shared JDBC connection with automatic reconnect
├── model/                  Person (abstract) → Guest, Staff · Room · Booking · Identifiable
├── dao/                    GenericDAO<T> → AbstractDAO<T> → RoomDAO, GuestDAO, BookingDAO, StaffDAO
│                           DashboardDAO (statistics)
├── view/                   Screens: MainFrame, BasePage (abstract) → DashboardPage, RoomsPage,
│                           GuestsPage, BookingsPage · LoginForm, BrandPanel, RoomTile, ReceiptDialog
├── ui/                     Reusable custom components: AnimatedButton, RoundedPanel, StatCard,
│                           Sidebar, SidebarItem, PageContainer, Toast, DonutChart, BarChart,
│                           StatusPill, Avatar, ValidatedTextField, StyledLabel, Animator, Theme...
└── util/                   A11y (accessibility helpers), Security (password hashing)
src/main/resources/icons/   SVG icons      src/main/resources/themes/   light / dark colour themes
sql/schema.sql              Database schema + sample data
docs/                       Report and screenshots
```

## How the brief's requirements are met
| Requirement | Where |
|---|---|
| **Java Swing framework** | The whole interface is Swing, styled with the open-source FlatLaf look and feel. |
| **Event handling (multiple listeners)** | **ActionListener** (every button and combo box) · **MouseListener** (hover animations, clicking room cards, double-clicking rows) · **KeyListener** (live search) · **ItemListener** (room type → price, show password, breakfast) · **ChangeListener** (date spinners → total) · **ListSelectionListener** (table rows → form) · **DocumentListener** (validation while typing) · **WindowListener** (confirm on exit) |
| **6+ Swing components** | JButton, JTextField, JPasswordField, JComboBox, JCheckBox, JRadioButton + ButtonGroup, JToggleButton, JList, JTable, JSpinner, JProgressBar, JScrollPane, JSeparator, JDialog, JOptionPane, JFrame |
| **2+ layout managers** | **BorderLayout** (window, pages, cards) · **GridLayout** (every form, `new GridLayout(6, 2, 8, 8)`, stat cards, button grids) · **FlowLayout** (radio groups, toolbars) · **GridBagLayout** (centring the login form) · **CardLayout** (switching between room grid and table) · **BoxLayout** (sidebar menu) |
| **Inheritance** | `Person` → `Guest`, `Staff` · `BasePage` → 4 pages · `AbstractDAO` → 4 DAOs · `JButton` → `AnimatedButton`, `SidebarItem` · `JPanel` → `RoundedPanel` → `StatCard`, `RoomTile` · `JTextField` → `ValidatedTextField` · `JLabel` → `StyledLabel` · `JComponent` → `AccessibleComponent` → charts, badges and toasts |
| **Polymorphism (overridden methods)** | `getRole()` and `getDisplayName()` called through `Person` · `MainFrame` drives every page through `BasePage[]` (`getTitle()`, `getIconName()`, `refresh()`) · `paintComponent()` overridden in every custom component · `getCardColor()` and `paintDecoration()` overridden in `StatCard` and `RoomTile` · `map()` in each DAO · `accessibleRole()` |
| **Accessibility** | `javax.accessibility`: every field has an `AccessibleContext` name and description · labels linked with `setLabelFor` and mnemonics · custom components get a proper `AccessibleRole` · full keyboard control and visible focus rings · dark mode and text sizes from 11 to 20 pt · errors shown with text and an outline, not colour alone |
| **Data persistence** | **Supabase (PostgreSQL)** through JDBC and `PreparedStatement`: full create, read, update and delete, search, statistics, plus foreign-key and uniqueness constraints. Database work runs on `SwingWorker` threads so the UI never freezes. |
| **DPG alignment** | MIT license · open standards (SQL, JDBC, SVG) · accessibility and inclusivity · privacy (hashed passwords, Row Level Security, no secrets in Git) · modular, scalable design |
| **Open-source license** | [MIT](LICENSE) |
| **Collaborative development** | GitHub issues, a branch per feature and pull requests (see *Contributing*) |

## Digital Public Good (DPG) alignment
- **Openness:** released under the MIT License, built on open standards (SQL, JDBC, SVG) and open-source libraries (FlatLaf, the PostgreSQL JDBC driver).
- **Inclusivity:** works with screen readers, can be used with the keyboard alone, has dark mode and adjustable text size. Nationality can be typed freely, and prices are shown in Leones (SLE).
- **Privacy and security:** passwords are hashed, every query is parameterised (protecting against SQL injection), Row Level Security blocks Supabase's public API from reading the tables, and credentials stay in a git-ignored file.
- **Scalability:** a layered design (model → DAO → view). A new module only needs a model, a DAO that extends `AbstractDAO`, and a page that extends `BasePage`.

## Contributing
1. Create an **issue** that describes the feature or bug.
2. Create a branch: `git checkout -b feature/short-name`
3. Commit with clear messages, then push the branch and open a **pull request** that links the issue.

## License
[MIT](LICENSE) © 2026 Serene Stay contributors
