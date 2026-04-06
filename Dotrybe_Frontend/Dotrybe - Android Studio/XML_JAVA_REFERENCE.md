# Updated XML & Java Layout Reference

## 1. Updated item_recent_booking.xml (Booking List Item)

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="horizontal"
    android:padding="12dp"
    android:gravity="center_vertical"
    android:background="@drawable/item_background">

    <TextView
        android:id="@+id/userName"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_weight="1.5"
        android:textSize="13sp"
        android:textColor="#1F2937" />

    <TextView
        android:id="@+id/serviceName"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_weight="2"
        android:textSize="13sp"
        android:textColor="#1F2937" />

    <TextView
        android:id="@+id/bookingDate"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_weight="1.2"
        android:textSize="13sp"
        android:textColor="#1F2937" />

    <!-- CHANGED: bookingAmount → bookingStatus -->
    <TextView
        android:id="@+id/bookingStatus"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_weight="1"
        android:textSize="12sp"
        android:textColor="#6366F1"
        android:textStyle="bold"
        android:gravity="end" />

</LinearLayout>
```

**Column Layout**:
- 1.5x width: User Name (e.g., "John Doe")
- 2x width: Service Name (e.g., "SEO Optimization")
- 1.2x width: Booking Date (e.g., "2025-12-30 22:24:05")
- 1x width: Status (e.g., "pending", "confirmed", "cancelled")

---

## 2. Added RecyclerView in activity_user_dashboard.xml

```xml
<androidx.recyclerview.widget.RecyclerView
    android:id="@+id/userRecentBookingsRecyclerView"
    android:layout_width="0dp"
    android:layout_height="0dp"
    android:layout_marginStart="24dp"
    android:layout_marginEnd="24dp"
    android:layout_marginTop="12dp"
    android:layout_marginBottom="12dp"
    app:layout_constraintTop_toBottomOf="@+id/recentBookingsTitle"
    app:layout_constraintStart_toStartOf="parent"
    app:layout_constraintEnd_toEndOf="parent"
    app:layout_constraintBottom_toTopOf="@+id/viewProfileButton"
    app:layoutManager="androidx.recyclerview.widget.LinearLayoutManager" />
```

**Position**: Below "Recent Bookings" title, above "View Profile" button

**Layout Structure**:
```
┌─────────────────────────────────────┐
│   Welcome, [User Name]        🔔    │
├─────────────────────────────────────┤
│ 📚 Book Services | 🤖 AI Tools | 💬 │
├─────────────────────────────────────┤
│  Recent Bookings          View All  │
│ ┌───────────────────────────────────┐│
│ │ User1 | SEO Optimization | ...    ││
│ │ User2 | Web Dev | ... | pending   ││
│ │ User3 | Content Writing| ... | ... ││
│ └───────────────────────────────────┘│
│                                       │
│    [📋 View Profile Button]           │
└─────────────────────────────────────┘
```

---

## 3. Updated RecentBookingsAdapter.java

### Before:
```java
holder.bookingAmount.setText(booking.getAmount());  // ❌ Showed price
```

### After:
```java
holder.bookingStatus.setText(booking.getStatus() != null ? booking.getStatus() : "pending");  // ✅ Shows status
```

### ViewHolder Class Change:

**Before**:
```java
static class BookingViewHolder extends RecyclerView.ViewHolder {
    TextView userName, serviceName, bookingDate, bookingAmount;  // ❌
    
    BookingViewHolder(@NonNull View itemView) {
        // ...
        bookingAmount = itemView.findViewById(R.id.bookingAmount);
    }
}
```

**After**:
```java
static class BookingViewHolder extends RecyclerView.ViewHolder {
    TextView userName, serviceName, bookingDate, bookingStatus;  // ✅
    
    BookingViewHolder(@NonNull View itemView) {
        // ...
        bookingStatus = itemView.findViewById(R.id.bookingStatus);
    }
}
```

---

## 4. New fetchUserBookings() Method in UserDashboardActivity

```java
private void fetchUserBookings() {
    // 1. Get logged-in user ID
    SharedPreferences loginPrefs = getSharedPreferences(ApiConstants.PREF_NAME, MODE_PRIVATE);
    int userId = loginPrefs.getInt(ApiConstants.PREF_USER_ID, 0);

    if (userId <= 0) {
        // User not logged in
        if (bookingsAdapter != null) {
            bookingsAdapter.setBookings(new ArrayList<>());
        }
        return;
    }

    // 2. Build URL with user_id parameter
    String url = ApiConstants.GET_USER_BOOKINGS_URL + "?user_id=" + userId;
    
    // 3. Make network request
    OkHttpClient client = new OkHttpClient();
    Request request = new Request.Builder()
            .url(url)
            .get()
            .build();

    // 4. Async callback
    client.newCall(request).enqueue(new Callback() {
        @Override
        public void onResponse(Call call, Response response) throws IOException {
            String resp = response.body() != null ? response.body().string() : "";
            try {
                // 5. Parse JSON response
                JSONObject obj = new JSONObject(resp);
                boolean status = obj.optBoolean("status", false);
                if (status) {
                    JSONArray arr = obj.optJSONArray("bookings");
                    List<Booking> bookings = new ArrayList<>();
                    if (arr != null) {
                        for (int i = 0; i < arr.length(); i++) {
                            JSONObject item = arr.getJSONObject(i);
                            Booking booking = new Booking(
                                    item.optInt("id", 0),
                                    item.optInt("user_id", 0),
                                    item.optInt("service_id", 0),
                                    item.optString("service_name", "Unknown"),
                                    item.optString("user_name", "User"),
                                    item.optString("booking_date", ""),
                                    item.optString("status", "pending"),
                                    0
                            );
                            bookings.add(booking);
                        }
                    }
                    
                    // 6. Update UI on main thread
                    runOnUiThread(() -> {
                        if (bookingsAdapter != null) {
                            bookingsAdapter.setBookings(bookings);
                        }
                    });
                }
            } catch (Exception e) {
                android.util.Log.e("UserDashboardActivity", "Parse error", e);
            }
        }

        @Override
        public void onFailure(Call call, IOException e) {
            android.util.Log.e("UserDashboardActivity", "Failed to fetch bookings", e);
        }
    });
}
```

**Expected API Response**:
```json
{
    "status": true,
    "bookings": [
        {
            "id": 1,
            "user_id": 2,
            "service_id": 2,
            "service_name": "SEO Optimization",
            "user_name": "John Doe",
            "booking_date": "2025-12-23 09:20:00",
            "status": "pending"
        },
        {
            "id": 2,
            "user_id": 2,
            "service_id": 1,
            "service_name": "Web Development",
            "user_name": "John Doe",
            "booking_date": "2025-12-30 22:24:05",
            "status": "confirmed"
        }
    ]
}
```

---

## 5. BroadcastReceiver Integration

When a new booking is created via `BookingHelper.bookServiceServer()`:

```
User Books Service
         ↓
BookingHelper.bookServiceServer(userId, serviceId, ...)
         ↓
POST to /api/book_service.php (server inserts booking)
         ↓
Response success
         ↓
Send broadcast: ACTION_BOOKING_CREATED
         ↓
UserDashboardActivity receives broadcast
         ↓
Calls fetchUserBookings() [refresh]
         ↓
RecyclerView updates with new booking
```

**No page reload needed** — automatic refresh via broadcast!

---

## Summary of Changes

| Component | Before | After | Impact |
|-----------|--------|-------|--------|
| Admin Booking Item | 4 columns (name, service, date, price) | 4 columns (name, service, date, status) | Shows status instead of price ✅ |
| User Dashboard | No bookings shown | RecyclerView with user bookings | User can see their bookings ✅ |
| Booking Adapter | References price field | References status field | Works for both admin & user ✅ |
| User Dashboard Fetch | None (only local prefs) | API fetch with user_id | Real-time server data ✅ |
| Broadcast Integration | Recreate activity | Selective fetch | Smooth UI update ✅ |

---

**All changes backward compatible** — Admin booking management still works unchanged!
