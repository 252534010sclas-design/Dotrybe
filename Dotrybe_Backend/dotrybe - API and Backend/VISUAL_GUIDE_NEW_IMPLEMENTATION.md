# Quick Visual Guide - User Management Flow

## 🎯 What Changed

### BEFORE (Had Problems)
```
┌─────────────────────────────────────┐
│   XAMPP Database (2 users)          │
└──────────────┬──────────────────────┘
               │
      ┌────────┴────────┐
      ▼                 ▼
  API Response    Local SQLite DB
  (2 users)      (2 + sample data)
      │                 │
      └────────┬────────┘
               ▼
        ❌ APP SHOWS MANY USERS
          (Confusion!)
```

### AFTER (Fixed)
```
┌─────────────────────────────────────┐
│   XAMPP Database (2 users)          │
└──────────────┬──────────────────────┘
               │
      ┌────────┴────────┐
      ▼                 ▼
  API Response       ❌ REMOVED
  (2 users)      Local SQLite DB

      ▼
  ✅ APP SHOWS EXACTLY 2 USERS
     (Clear & Correct!)
```

---

## 📱 User List Screen Flow

```
User Opens App
      │
      ▼
┌──────────────────────────┐
│ AdminUsersActivity       │
│ onCreate()               │
└──────────┬───────────────┘
           │
           ▼
┌──────────────────────────┐
│ loadUsersFromApi()       │
│ POST /get_admin_users.php│
└──────────┬───────────────┘
           │
      ┌────┴────┐
      ▼         ▼
   Success    Failure
      │         │
      ▼         ▼
   Parse      Show Error
   JSON       Message
      │
      ▼
┌──────────────────────────┐
│ Update RecyclerView      │
│ with AdminUsersAdapter   │
│                          │
│ Name | Email | Status    │
│ User1| user1@| active    │
│ User2| user2@| active    │
└──────────────────────────┘
      │
      ▼
┌──────────────────────────┐
│ updateCounts()           │
│ Total: 2                 │
│ Active: 2                │
│ Blocked: 0               │
└──────────────────────────┘
```

---

## 🔍 Search Flow

```
User types "user1" in search
           │
           ▼
┌──────────────────────────┐
│ TextWatcher              │
│ onTextChanged()          │
└──────────┬───────────────┘
           │
           ▼
┌──────────────────────────┐
│ filterUsers("user1")     │
│                          │
│ Loop allUsers from API   │
│ Filter by name/email     │
│ Add matching to users[]  │
└──────────┬───────────────┘
           │
           ▼
┌──────────────────────────┐
│ Update Adapter           │
│                          │
│ Name    | Email | Status │
│ User1   | user1@| active │
│                          │
│ (User2 filtered out)     │
└──────────────────────────┘
```

---

## 👤 View User Details Flow

```
User clicks "View" button
           │
           ▼
┌──────────────────────────┐
│ onView(AdminUser)        │
│ Pass user_id to intent   │
└──────────┬───────────────┘
           │
           ▼
┌──────────────────────────┐
│ UserDetailActivity       │
│ onCreate()               │
│ Get user_id from intent  │
└──────────┬───────────────┘
           │
           ▼
┌──────────────────────────┐
│ fetchUserDetails()       │
│ POST /get_admin_users.php│
│ Search by user_id        │
└──────────┬───────────────┘
           │
           ▼
┌──────────────────────────┐
│ displayUserDetails()     │
│                          │
│ Name:     User1          │
│ Email:    user1@ex.com   │
│ Phone:    123-456-7890   │
│ Status:   active         │
│                          │
│ [Block] [Delete]         │
└──────────────────────────┘
```

---

## 🚫 Block User Flow

```
User clicks "Block" button
           │
           ▼
┌──────────────────────────┐
│ toggleBlock()            │
│ is_blocked = true        │
└──────────┬───────────────┘
           │
           ▼
┌──────────────────────────┐
│ ApiClient.postJson()     │
│ POST /block_user.php     │
│ Body: {"user_id": 1,     │
│        "is_blocked":true}│
└──────────┬───────────────┘
           │
      ┌────┴────┐
      ▼         ▼
   Success    Failure
      │         │
      ▼         ▼
   Update    Show Error
   Status    Message
      │
      ▼
┌──────────────────────────┐
│ Toast: "User blocked"    │
│ Finish activity          │
│ Return to list           │
│ (Auto-refreshes)         │
└──────────────────────────┘
```

---

## 🗑️ Delete User Flow

```
User clicks "Delete" button
           │
           ▼
┌──────────────────────────┐
│ Show Confirmation        │
│ Dialog                   │
│                          │
│ "Delete user and data?"  │
│ [Cancel] [Delete]        │
└──────────┬───────────────┘
           │
      ┌────┴────┐
      ▼         ▼
   Cancel    Delete
      │         │
      ▼         ▼
   Close    deleteUser()
            POST /delete_user.php
            Body: {"user_id": 1}
               │
            ┌──┴──┐
            ▼     ▼
         Success Failure
            │     │
            ▼     ▼
         Remove  Show Error
         from DB Message
            │
            ▼
      Toast: "User deleted"
      Return to list
      (Auto-refreshes)
```

---

## 📊 Data Structure

### User Object (from API)
```json
{
  "id": "1",
  "name": "User One",
  "email": "user1@example.com",
  "phone": "1234567890",
  "status": "active"
}
```

### AdminUser Class
```java
class AdminUser {
    String id;
    String name;
    String email;
    String phone;
    String status;
    int totalBookings;
}
```

### List in Memory
```
allUsers (from API)
├─ User(id=1, name="User1", ...)
└─ User(id=2, name="User2", ...)

users (filtered for display)
├─ User(id=1, name="User1", ...)
└─ User(id=2, name="User2", ...)
```

---

## 🔄 Refresh Pattern

```
Activity appears on screen
      │
      ▼
   onResume()
      │
      ▼
loadUsersFromApi()
      │
      ▼
Fetches latest from database
      │
      ▼
Updates display
      │
      ▼
User sees latest data
```

---

## ✅ Error Handling

```
loadUsersFromApi()
      │
      ├─ onSuccess()
      │  ├─ Parse JSON
      │  ├─ Create AdminUser objects
      │  ├─ Update RecyclerView
      │  └─ Calculate counts
      │
      └─ onFailure()
         └─ Show Toast error message
            Don't show stale data
            Don't crash app
```

---

## 🎨 Status Color Coding

```
Status     │ Color
-----------|------------------
active     │ Green (#10B981)
blocked    │ Red (#EF4444)
other      │ Gray (#6B7280)
```

---

## 📋 Counts Display

```
┌─────────────────┐
│ Total Users: 2  │
│ Active: 2       │
│ Blocked: 0      │
└─────────────────┘

Calculated from allUsers[] array
Updated whenever data refreshes
```

---

## 🔐 Access Control

```
Only Admin Users Can:
  ✅ View user list
  ✅ Search users
  ✅ View user details
  ✅ Block/Unblock users
  ✅ Delete users

Regular Users CANNOT:
  ❌ Access AdminUsersActivity
```

---

## 📱 Layout Structure

```
activity_admin_users.xml
├─ Toolbar
├─ EditText (search)
├─ TextViews (counts)
│  ├─ totalUsersCount
│  ├─ activeUsersCount
│  └─ blockedUsersCount
└─ RecyclerView
   └─ item_admin_user.xml (repeated per user)
      ├─ ImageView (avatar)
      ├─ TextView (name)
      ├─ TextView (email)
      ├─ TextView (phone)
      ├─ TextView (status)
      ├─ TextView (bookings)
      └─ ImageButton (view)
```

---

## ✨ Summary

| Step | Old | New |
|------|-----|-----|
| 1. Open List | Local DB | API |
| 2. Display | 6+ users | 2 users |
| 3. Search | Local DB | Fetched data |
| 4. View Details | Intent extras | Fresh API |
| 5. Block | API call | API call |
| 6. Delete | API call | API call |
| 7. Refresh | Manual | Auto on resume |

**Result**: Clean, single source of truth, shows only database users! ✅
