# STI College Lost and Found Management System

A web system where STI students report lost and found items, claim found items, and where admins review claims and keep the records. Built for the Final Performance Task in **Object-Oriented Programming** and **Data Structures**.

**Stack:** Java 17, Spring Boot 3.3.5, Spring MVC, Spring Data JPA, Spring Security, Thymeleaf, H2 file database, Maven.

**Rules followed:** no JavaScript anywhere (confirmations and menus use pure HTML and CSS), at most 9 pages, at most 5 sidebar links per role.

---

## 1. How to run (VS Code)

1. Install **JDK 17 or newer** (JDK 21 also works).
2. Open the `sti-lost-found-spec` folder in VS Code.
3. Open `src/main/java/com/sti/lostfound/LostFoundApplication.java` and click **Run | Debug**.
4. Wait for the terminal to show `Started LostFoundApplication`.
5. Open **http://localhost:8080** in the browser and press **Ctrl+F5** after each restart.

The database is created automatically in the `data` folder, and the sample data is added on the first run.

### Demo accounts

| Role    | Email             | Password     |
|---------|-------------------|--------------|
| Admin   | admin@sti.edu     | Admin123!    |
| Student | student@sti.edu   | Student123!  |

Two more students use the same password: `student2@sti.edu` and `student3@sti.edu`.

### Sample data

1 admin, 3 students, 6 items (lost and found), and 2 pending claims.

### Resetting the database

Stop the app first. Then delete or rename `data/lostfound.mv.db`. The app creates a fresh database with the sample data on the next run. **This deletes all records**, so back up the `data` folder first if you want to keep them.

---

## 2. Pages (9 total)

| # | Page | URL | Who |
|---|------|-----|-----|
| 1 | Login | `/login` | Everyone |
| 2 | Student Dashboard | `/student/dashboard` | Student |
| 3 | Report an Item (Lost or Found) | `/student/report` | Student |
| 4 | Browse Items | `/student/browse` | Student |
| 5 | My Activity | `/student/activity` | Student |
| 6 | Item Details (with the claim form) | `/items/{id}` | Everyone signed in |
| 7 | Admin Dashboard | `/admin/dashboard` | Admin |
| 8 | Manage (Items, Claims, Users tabs) | `/admin/manage` | Admin |
| 9 | History and Records | `/admin/history` | Admin |

The "Access denied" page is shown when a user opens a page their role cannot use. It is not counted as one of the 9 pages.

---

## 3. Features

- **Report** a lost or found item, with an optional photo (PNG or JPEG, max 5 MB).
- **Browse** items with a keyword search and filters for category and status.
- **Claim** a found item. The claimant explains why it is theirs and lists proof.
- **Review claims** in first-come, first-served order. Approving a claim rejects the other claims on the same item.
- **Undo** the last admin action from the dashboard.
- **History** shows the audit log, with a keyword and date-range filter. Admins can delete checked lines.
- **Accounts:** admins add, edit, activate, deactivate, and delete users. Accounts with reports or claims cannot be deleted.

### Anti-theft features (unique to this system)

1. **Secret mark:** the finder sets a hidden detail on each FOUND item (for example, a sticker inside the lid). It is stored hashed with `PasswordEncoder` and is never shown on the website. A claimant must answer it correctly before the claim is submitted.
2. **Pickup code:** when a claim is approved, a random 6-digit code is created. The claimant sees it in **My Activity**. The admin must type it before marking the item as handed over. The code is never shown on the Manage page.
3. **Private proof photo:** the claimant can attach a photo of themselves with the item. It is saved in a private folder, not the public uploads folder, and is served only to the claimant and admins.

---

## 4. OOP topics and where they are used

| Topic | Where | What it does |
|-------|-------|--------------|
| **Inheritance** | `User` → `Student`, `Admin` (`model/`) | Shared fields in `User`; each subclass adds its own behavior. |
| **Polymorphism** | `User.getDashboardUrl()`, `getMenuLinks()`, `getRole()` | Each role gets its own dashboard and sidebar links without `if` checks everywhere. |
| **Encapsulation** | `Item`, `Claim`, `User` | Private fields, with setters that validate input. |
| **Abstraction** | `ItemService` and `ClaimService` (interfaces) with `*Impl` classes | Controllers use the interface and never touch the repository directly. |
| **Method overloading** | `ItemService.search(keyword)` and `search(keyword, category, status)`; `ItemRecordList` | The same name, with different parameters, for simple and full search. |
| **Enums with rules** | `ItemStatus`, `ClaimStatus` (`canTransitionTo()`) | Only allowed status changes can happen. |
| **Records** | `AdminAction`, `MenuLink` | Short immutable data holders. |

---

## 5. Data Structures topics and where they are used

| Structure | Java class | Where it is used |
|-----------|------------|------------------|
| **ArrayList** | `ItemRecordList` | Browse search and filters (checks each item in a loop). |
| **HashMap** | `ItemIndex` | Finds one item by id instantly, for Item Details. |
| **Queue** (FIFO, `ArrayDeque`) | `PendingClaimQueue` | Pending claims are reviewed first come, first served. |
| **Stack** (LIFO, `ArrayDeque`) | `RecentActionStack` | Recent admin actions; the top one is undone first. |

`DataStructureManager` holds all four structures and keeps them in sync with the database. `DataInitializer` fills them at startup.

---

## 6. Security

- Passwords are hashed with `PasswordEncoder` (BCrypt). They are never stored in plain text.
- `SecurityConfig` controls access: `/admin/**` for admins only, `/student/**` for students only, and everything else needs login.
- CSRF protection stays on. Thymeleaf forms include the hidden token.
- Proof photos are served only through `/claims/{id}/proof`, which checks the viewer's role and identity.
- Secret marks are hashed and never shown in public pages.

---

## 7. Pure CSS confirmations (no JavaScript)

Deleting an account and cancelling a lost report use a hidden checkbox and a label. The confirmation box appears only when the checkbox is checked. The menu on phones works the same way.

---

## 8. Rules and Regulations

> **[Paste the Rules and Regulations text from the old system here.]**

---

## 9. Five-minute demo script

1. **Login as the student** (`student@sti.edu`). Show the dashboard counts and the sidebar, which has 4 links.
2. **Report a FOUND item.** Fill in the form, set a **secret mark**, and submit. Point out that the mark is hidden.
3. **Log in as the other student** (`student2@sti.edu`). Open the found item, and show the claim form asking for the secret mark. Try a wrong mark (rejected), then the right mark. Attach a proof photo.
4. **Log in as the admin** (`admin@sti.edu`). The dashboard shows the next claim in the queue. Open **Manage > Claims** and **Approve** the claim.
5. **Back to the claimant.** Open **My Activity** and show the **pickup code**.
6. **Admin marks it handed over.** Enter a wrong code (rejected), then the right code. The item becomes **RETURNED**.
7. **Undo** from the admin dashboard, and show the **History** page.
8. Explain one OOP topic (inheritance and polymorphism with `getDashboardUrl()`) and one DSA topic (the Queue for claims and the Stack for Undo).

---

## 10. Project structure

```
src/main/java/com/sti/lostfound/
  config/        Security, data seeding, web settings
  controller/    Pages and form handling
  datastructure/ ArrayList, HashMap, Queue, and Stack classes
  dto/           Form data with validation
  exception/     Custom errors
  model/         Entities: User, Student, Admin, Item, Claim, enums
  repository/    Database access (Spring Data JPA)
  security/      Login user details
  service/       Interfaces and implementations
src/main/resources/
  templates/     Thymeleaf pages and fragments
  static/css/    The stylesheet (no JavaScript)
```
