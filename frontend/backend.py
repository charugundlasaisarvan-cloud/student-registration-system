from fastapi import FastAPI, HTTPException, Depends, status, Header
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel
from datetime import datetime, timedelta
import jwt
import json
import os
from typing import Optional, List
import hashlib

app = FastAPI(title="CampusFlow API")

# CORS configuration
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# Configuration
SECRET_KEY = "your-secret-key-change-in-production"
ALGORITHM = "HS256"
DATA_FILE = "data.json"

# Models
class LoginRequest(BaseModel):
    email: str
    password: str

class RegisterRequest(BaseModel):
    fullName: str
    email: str
    password: str

class ApplicationSubmission(BaseModel):
    phone: str
    dateOfBirth: str
    gender: str
    addressLine: str
    city: str
    state: str
    postalCode: str
    guardianName: str
    courseName: str
    departmentName: str
    semester: int
    enrollmentYear: int
    previousQualification: str
    statementOfPurpose: str

class StatusUpdate(BaseModel):
    status: str

# Database helpers
def load_data():
    if os.path.exists(DATA_FILE):
        with open(DATA_FILE, 'r') as f:
            return json.load(f)
    return {"users": [], "applications": []}

def save_data(data):
    with open(DATA_FILE, 'w') as f:
        json.dump(data, f, indent=2)

def hash_password(password):
    return hashlib.sha256(password.encode()).hexdigest()

def verify_password(stored_hash, password):
    return stored_hash == hash_password(password)

def create_token(email: str, role: str, fullName: str):
    payload = {
        "email": email,
        "role": role,
        "fullName": fullName,
        "exp": datetime.utcnow() + timedelta(days=7)
    }
    token = jwt.encode(payload, SECRET_KEY, algorithm=ALGORITHM)
    return token

def verify_token(token: str):
    try:
        payload = jwt.decode(token, SECRET_KEY, algorithms=[ALGORITHM])
        return payload
    except:
        raise HTTPException(status_code=401, detail="Invalid token")

def get_current_user(authorization: Optional[str] = Header(None)):
    if not authorization or not authorization.startswith("Bearer "):
        raise HTTPException(status_code=401, detail="Missing or invalid authorization header")
    token = authorization.replace("Bearer ", "")
    return verify_token(token)

# Seed initial data
def init_data():
    data = load_data()
    if not data.get("users"):
        data["users"] = [
            {
                "id": 1,
                "fullName": "Admin User",
                "email": "admin@college.edu",
                "password": hash_password("Admin@123"),
                "role": "ADMIN"
            },
            {
                "id": 2,
                "fullName": "Student User",
                "email": "student@college.edu",
                "password": hash_password("Student@123"),
                "role": "STUDENT"
            }
        ]
        data["applications"] = []
        save_data(data)

init_data()

# Routes
@app.get("/")
def read_root():
    return {"message": "CampusFlow API is running"}

@app.post("/auth/login")
def login(request: LoginRequest):
    data = load_data()
    user = next((u for u in data["users"] if u["email"] == request.email.lower()), None)
    
    if not user or not verify_password(user["password"], request.password):
        raise HTTPException(status_code=401, detail="Invalid email or password")
    
    token = create_token(user["email"], user["role"], user["fullName"])
    return {
        "token": token,
        "email": user["email"],
        "role": user["role"],
        "fullName": user["fullName"]
    }

@app.post("/auth/register")
def register(request: RegisterRequest):
    data = load_data()
    
    if any(u["email"] == request.email.lower() for u in data["users"]):
        raise HTTPException(status_code=400, detail="Email already exists")
    
    new_id = max([u["id"] for u in data["users"]], default=0) + 1
    new_user = {
        "id": new_id,
        "fullName": request.fullName,
        "email": request.email.lower(),
        "password": hash_password(request.password),
        "role": "STUDENT"
    }
    data["users"].append(new_user)
    save_data(data)
    
    token = create_token(new_user["email"], new_user["role"], new_user["fullName"])
    return {
        "token": token,
        "email": new_user["email"],
        "role": new_user["role"],
        "fullName": new_user["fullName"]
    }

@app.post("/applications")
def submit_application(request: ApplicationSubmission, current_user: dict = Depends(get_current_user)):
    data = load_data()
    app_id = max([a.get("id", 0) for a in data["applications"]], default=0) + 1
    
    new_app = {
        "id": app_id,
        "studentEmail": current_user["email"],
        "fullName": current_user["fullName"],
        "studentName": current_user["fullName"],
        "status": "PENDING",
        "submittedAt": datetime.utcnow().isoformat(),
        **request.dict()
    }
    data["applications"].append(new_app)
    save_data(data)
    
    return {"message": "Application submitted successfully", "id": app_id}

@app.get("/applications")
def get_applications(current_user: dict = Depends(get_current_user)):
    data = load_data()
    
    if current_user["role"] == "ADMIN":
        return data["applications"]
    else:
        return [a for a in data["applications"] if a["studentEmail"] == current_user["email"]]

@app.delete("/applications/{app_id}")
def delete_application(app_id: int, current_user: dict = Depends(get_current_user)):
    data = load_data()
    app = next((a for a in data["applications"] if a["id"] == app_id), None)
    
    if not app:
        raise HTTPException(status_code=404, detail="Application not found")
    
    if current_user["role"] != "ADMIN" and app["studentEmail"] != current_user["email"]:
        raise HTTPException(status_code=403, detail="Unauthorized")
    
    data["applications"] = [a for a in data["applications"] if a["id"] != app_id]
    save_data(data)
    
    return {"message": "Application deleted"}

@app.patch("/applications/{app_id}/status")
def update_status(app_id: int, request: StatusUpdate, current_user: dict = Depends(get_current_user)):
    if current_user["role"] != "ADMIN":
        raise HTTPException(status_code=403, detail="Only admins can update status")
    
    data = load_data()
    app = next((a for a in data["applications"] if a["id"] == app_id), None)
    
    if not app:
        raise HTTPException(status_code=404, detail="Application not found")
    
    app["status"] = request.status
    save_data(data)
    
    return {"message": "Status updated", "status": request.status}

if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=8001)
