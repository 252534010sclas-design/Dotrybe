# Dotrybe

Dotrybe is a full-stack application that includes:

- **PHP Backend**
- **AI Backend** (Python + FastAPI + Local LLM)
- **Android Frontend**
- **MySQL Database**

This project is designed to run locally using:

- **XAMPP (Apache only)**
- **MySQL Community Server**
- **Mistral (Local LLM)**

---

## 📁 Project Structure

```bash
Dotrybe/
├── Dotrybe_Backend/
│   └── dotrybe - API and Backend/
│       └── dotrybe_ai_backend/
├── Frontend_Android/
└── README.md
```

---

## 🧰 Requirements

Before running the project, install the following:

- [Git](https://git-scm.com/)
- [XAMPP](https://www.apachefriends.org/) (**Apache only**)
- [MySQL Community Server](https://dev.mysql.com/downloads/mysql/)
- [Python 3.x](https://www.python.org/downloads/)
- [Android Studio](https://developer.android.com/studio)
- **Mistral (Local LLM)**

---

## ⚠️ Important Notes Before You Start

### Use Only Apache from XAMPP
In **XAMPP**, start:

- ✅ **Apache**

Do **NOT** use:

- ❌ MySQL from XAMPP

---

### Use MySQL Community Server Instead
This project uses:

- ✅ **MySQL Community Server**
- Expected Windows service name:
  ```bash
  MySQL80
  ```

---

### Mistral Must Be Running
The AI backend depends on a **local Mistral model**.

Before starting the backend:

- ✅ Make sure **Mistral is installed**
- ✅ Make sure **Mistral is running locally**

---

# 🚀 Setup Guide

## 1) Clone the Repository

```bash
git clone https://github.com/252534010sclas-design/Dotrybe.git
cd Dotrybe
```

---

## 2) Move Backend to XAMPP `htdocs`

Copy the backend folder:

```bash
Dotrybe_Backend/dotrybe - API and Backend
```

and place it inside:

```bash
C:\xampp\htdocs\
```

### Expected Final Path

```bash
C:\xampp\htdocs\dotrybe\
```

### AI Backend Path

```bash
C:\xampp\htdocs\dotrybe\dotrybe_ai_backend
```

> **Important:**  
> The backend must be inside `htdocs` for Apache/PHP to serve it correctly.

---

## 3) Start Required Services

Before running the project, make sure the following are running:

### ✅ Start MySQL Community Server
The startup script checks for:

```bash
MySQL80
```

If it is not running, the script will try to start it automatically.

---

### ✅ Start Mistral
Make sure your **local Mistral model is running** before starting the AI backend.

---

### ✅ Start Apache in XAMPP
Open **XAMPP Control Panel** and start:

- **Apache**

Do **not** start MySQL from XAMPP.

---

# 🧠 AI Backend Setup

Go to the AI backend folder:

```bash
C:\xampp\htdocs\dotrybe\dotrybe_ai_backend
```

---

## 4) Create Python Virtual Environment

If not already created, run:

```bash
python -m venv venv
```

Activate it:

```bash
venv\Scripts\activate
```

Install required dependencies:

```bash
pip install -r requirements.txt
```

---

# ▶️ Running the Application

## Recommended Method

Run the startup file:

```bash
start.cmd
```

This is the **main startup script** for the AI backend.

---

# ⚙️ What `start.cmd` Does

The script automatically performs the following:

---

## 1. Checks / Starts MySQL Community Server

It checks whether the following Windows service is running:

```bash
MySQL80
```

If not running, it attempts to start it automatically.

---

## 2. Checks Apache (XAMPP)

It checks whether Apache is already running.

If Apache is not running, it will show a warning.

### If you see this:
```text
Apache (XAMPP) | WARN (Not running)
```

### Then do this:
Open **XAMPP** and manually start **Apache**.

---

## 3. Activates Python Virtual Environment

The script moves to:

```bash
C:\xampp\htdocs\dotrybe\dotrybe_ai_backend
```

Then it checks for the virtual environment:

```bash
venv\Scripts\activate.bat
```

If not found, the script will stop.

---

## 4. Runs Endpoint Sync Script

The startup file also runs:

```bash
python D:\P\Mobile_App\Projects\Dotrybe\scripts\update_endpoints.py
```

This script updates or syncs API endpoint references before starting the backend.

> **Important:**  
> If your project is stored in a different location, you must update this path inside `start.cmd`.

---

## 5. Starts FastAPI Server

Finally, the script starts the AI backend using:

```bash
uvicorn main:app --reload --host 0.0.0.0 --port 8000
```

This starts the backend server on:

```bash
http://localhost:8000
```

---

# 🌐 Backend URLs

Once the backend starts successfully:

## API Base URL
```bash
http://localhost:8000
```

## Swagger API Docs
```bash
http://localhost:8000/docs
```

You can open `/docs` in your browser to verify the AI backend is running correctly.

---

# 📱 Android Frontend Setup

Open the Android frontend project in **Android Studio**.

---

## Backend URL for Android App

### If using Android Emulator:
```bash
http://10.0.2.2:8000
```

### If using a Physical Android Device:
```bash
http://<your-local-ip>:8000
```

Example:

```bash
http://192.168.1.10:8000
```

> **Important:**  
> For physical device testing:
- Your phone and PC must be on the **same Wi-Fi network**
- Port **8000** must not be blocked by firewall

---

# ✅ Quick Start Summary

If you just want the shortest possible steps:

```text
1. Clone the repo
2. Move backend into C:\xampp\htdocs\
3. Start MySQL Community Server
4. Start Mistral locally
5. Start Apache in XAMPP
6. Open dotrybe_ai_backend
7. Create venv and install requirements
8. Run start.cmd
9. Open http://localhost:8000/docs
10. Run Android app
```

---

# 🛠️ Troubleshooting

## Apache Warning
### Problem
```text
Apache (XAMPP) | WARN (Not running)
```

### Fix
Open **XAMPP** and start **Apache** manually.

---

## Python Virtual Environment Error
### Problem
```text
Python Virtual Env | ERROR
```

### Fix
Run:

```bash
python -m venv venv
venv\Scripts\activate
pip install -r requirements.txt
```

---

## Endpoint Sync Error
### Problem
```text
Endpoint Sync | ERROR
```

### Fix
Check whether this file exists:

```bash
D:\P\Mobile_App\Projects\Dotrybe\scripts\update_endpoints.py
```

If your local path is different, update the path inside `start.cmd`.

---

## Backend Not Opening
### Problem
`http://localhost:8000/docs` does not load

### Fix
Check:

- Is **Mistral** running?
- Is **MySQL80** running?
- Is **Apache** running?
- Did the virtual environment activate correctly?
- Are dependencies installed?

You may also install these manually if needed:

```bash
pip install fastapi uvicorn
```

---

## Android App Not Connecting
### Fix
- Use `10.0.2.2` if using emulator
- Use your PC’s local IP if using physical device
- Ensure both devices are on the same network
- Ensure firewall is not blocking port `8000`

---

# 🧪 Tech Stack

## Backend
- PHP
- Apache (XAMPP)

## AI Backend
- Python
- FastAPI
- Uvicorn
- Mistral (Local LLM)

## Database
- MySQL Community Server

## Frontend
- Android

---

# 🔗 Repository

GitHub Repository:  
[https://github.com/252534010sclas-design/Dotrybe](https://github.com/252534010sclas-design/Dotrybe)

---

# 👨‍💻 Author

Developed as part of the **Dotrybe** project.
