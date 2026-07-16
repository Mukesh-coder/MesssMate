const express = require('express');
const fs = require('fs');
const path = require('path');

const app = express();
const PORT = process.env.PORT || 3000;
const DB_FILE = path.join(__dirname, 'db_store.json');

app.use(express.json());
app.use(express.static(path.join(__dirname, 'public')));

// Download Android APK route
app.get('/download-apk', (req, res) => {
  const apkPath = path.resolve(__dirname, '../../MessMate.apk');
  if (fs.existsSync(apkPath)) {
    res.download(apkPath, 'MessMate.apk');
  } else {
    res.status(404).json({ error: "MessMate.apk is currently being packaged, please check back in a moment." });
  }
});

// Helper to write logs with timestamp
function addLog(logsList, event) {
  const now = new Date();
  const timeStr = now.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
  const fullLog = `[${timeStr}] ${event}`;
  logsList.unshift(fullLog);
  if (logsList.length > 30) {
    logsList.pop();
  }
}

// Initial seed data
const initialData = {
  metrics: {
    downloads: 1248,
    activeUsers: 432,
    systemHealth: "optimal" // "optimal" | "maintenance" | "critical"
  },
  logs: [
    "[10:15 AM] Super Admin initialized tracking console",
    "[09:42 AM] Database backup successfully uploaded to cloud storage",
    "[09:12 AM] Broadcast notification sent: 'Breakfast menus are now live!'",
    "[08:30 AM] Health Check: All node servers responding at < 45ms",
    "[07:15 AM] Daemon Sync completed with Firebase Realtime database"
  ],
  users: [
    { phoneNumber: "+91 98765 43210", role: "student", userName: "Riya Sharma", userEmail: "riya.sharma@campus.edu", dietaryPreference: "veg", hostelName: "Ramanujan Hostel", status: "active", registrationDate: "2026-07-10" },
    { phoneNumber: "+91 91234 56789", role: "student", userName: "Aman Verma", userEmail: "aman.verma@campus.edu", dietaryPreference: "veg", hostelName: "Aryabhatta Hostel", status: "active", registrationDate: "2026-07-12" },
    { phoneNumber: "+91 93456 78901", role: "student", userName: "Suresh Pillai", userEmail: "suresh.pillai@campus.edu", dietaryPreference: "any", hostelName: "Kalam Hostel", status: "active", registrationDate: "2026-07-13" },
    { phoneNumber: "+91 94567 89012", role: "student", userName: "Rohit Sen", userEmail: "rohit.sen@campus.edu", dietaryPreference: "non-veg", hostelName: "Ramanujan Hostel", status: "suspended", registrationDate: "2026-07-14" },
    { phoneNumber: "+91 98765 11111", role: "owner", userName: "Raj Kumar", userEmail: "raj.annapurna@campus.edu", dietaryPreference: "any", hostelName: "", status: "active", registrationDate: "2026-07-10" },
    { phoneNumber: "+91 98765 22222", role: "owner", userName: "Venkat Rao", userEmail: "venkat.dakshin@campus.edu", dietaryPreference: "any", hostelName: "", status: "active", registrationDate: "2026-07-11" },
    { phoneNumber: "+91 98765 33333", role: "owner", userName: "Linda Chen", userEmail: "linda.dragon@campus.edu", dietaryPreference: "any", hostelName: "", status: "active", registrationDate: "2026-07-12" },
    { phoneNumber: "+91 98765 44444", role: "owner", userName: "Mohan Jha", userEmail: "mohan.central@campus.edu", dietaryPreference: "any", hostelName: "", status: "active", registrationDate: "2026-07-13" }
  ],
  messes: [
    {
      messId: "annapurna_mess",
      ownerId: "+91 98765 11111",
      name: "Annapurna Pure Veg Mess",
      description: "Homely, clean vegetarian dining facility catering primarily to traditional tastes with authentic North Indian options.",
      address: "Near Ramanujan Hostel Block A, Ground Floor",
      contactNumber: "+91 98765 11111",
      breakfastTime: "07:30 AM - 09:30 AM",
      lunchTime: "12:30 PM - 02:30 PM",
      dinnerTime: "07:30 PM - 09:30 PM",
      cuisineTags: "Veg, North Indian, Gujarati",
      coverImageUrl: "https://images.unsplash.com/photo-1541832676-9b763b0239ab?w=600",
      status: "open",
      avgRating: 4.5,
      followerCount: 245,
      monthlyPrice: 3200
    },
    {
      messId: "dakshin_canteen",
      ownerId: "+91 98765 22222",
      name: "Dakshin Flavors Canteen",
      description: "Specialized South Indian canteen serving crispy dosas, fluffy idlis, and traditional sambar. Delighting campus taste buds daily.",
      address: "Food Court Building, Shop No. 4, Upper Ground",
      contactNumber: "+91 98765 22222",
      breakfastTime: "07:00 AM - 10:00 AM",
      lunchTime: "12:00 PM - 03:00 PM",
      dinnerTime: "07:00 PM - 10:00 PM",
      cuisineTags: "South Indian, Snacks",
      coverImageUrl: "https://images.unsplash.com/photo-1589301760014-d929f3979dbc?w=600",
      status: "open",
      avgRating: 4.2,
      followerCount: 189,
      monthlyPrice: 2800
    },
    {
      messId: "dragon_house",
      ownerId: "+91 98765 33333",
      name: "The Dragon House",
      description: "Fast-paced Indo-Chinese canteens providing hot noodles, fried rice, and tangy gravies popular among night-owls.",
      address: "Student Center, Behind Kalam Hostel",
      contactNumber: "+91 98765 33333",
      breakfastTime: "08:00 AM - 10:00 AM",
      lunchTime: "01:00 PM - 03:00 PM",
      dinnerTime: "08:00 PM - 11:30 PM",
      cuisineTags: "Indo-Chinese, Spicy, Fast Food",
      coverImageUrl: "https://images.unsplash.com/photo-1552566626-52f8b828add9?w=600",
      status: "open",
      avgRating: 3.9,
      followerCount: 156,
      monthlyPrice: 3500
    },
    {
      messId: "central_mess",
      ownerId: "+91 98765 44444",
      name: "Central Multi-Cuisine Mess",
      description: "The largest campus mess offering non-veg options twice a week and an expansive menu covering multiple regions.",
      address: "Central Administrative Square, East Wing",
      contactNumber: "+91 98765 44444",
      breakfastTime: "07:30 AM - 09:30 AM",
      lunchTime: "12:30 PM - 02:30 PM",
      dinnerTime: "07:30 PM - 09:30 PM",
      cuisineTags: "Multi-Cuisine, Non-Veg Allowed",
      coverImageUrl: "https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?w=600",
      status: "closed",
      avgRating: 4.0,
      followerCount: 312,
      monthlyPrice: 3800
    }
  ],
  feedback: [
    { feedbackId: 1, messId: "annapurna_mess", studentName: "Riya Sharma", rating: 5, comment: "Absolutely love the pure veg food here! Tastes just like home. Highly recommend.", createdAt: Date.now() - 3600000 * 2 },
    { feedbackId: 2, messId: "dakshin_canteen", studentName: "Suresh Pillai", rating: 4, comment: "Authentic South Indian taste. Sambar could be a bit spicier, but idlis are super soft!", createdAt: Date.now() - 3600000 * 4 },
    { feedbackId: 3, messId: "dragon_house", studentName: "Aman Verma", rating: 3, comment: "Noodles are tasty but a bit too oily. Good options for late night cravings though.", createdAt: Date.now() - 3600000 * 12 },
    { feedbackId: 4, messId: "central_mess", studentName: "Rahul Kumar", rating: 4, comment: "Huge selection and clean dining area. Chicken curry on Sunday is delicious!", createdAt: Date.now() - 3600000 * 24 }
  ]
};

// Ensure database file exists
function loadData() {
  try {
    if (fs.existsSync(DB_FILE)) {
      const content = fs.readFileSync(DB_FILE, 'utf8');
      return JSON.parse(content);
    }
  } catch (err) {
    console.error("Error reading db file, seeding instead:", err);
  }
  fs.writeFileSync(DB_FILE, JSON.stringify(initialData, null, 2), 'utf8');
  return initialData;
}

function saveData(data) {
  try {
    fs.writeFileSync(DB_FILE, JSON.stringify(data, null, 2), 'utf8');
  } catch (err) {
    console.error("Error saving db file:", err);
  }
}

// REST APIs
app.get('/api/metrics', (req, res) => {
  const data = loadData();
  res.json({
    metrics: data.metrics,
    logs: data.logs
  });
});

app.post('/api/metrics/simulate-downloads', (req, res) => {
  const data = loadData();
  const downloadsInc = Math.floor(Math.random() * 31) + 15; // 15-45
  const activeInc = Math.floor(Math.random() * 11) + 5; // 5-15
  
  data.metrics.downloads += downloadsInc;
  data.metrics.activeUsers += activeInc;
  
  addLog(data.logs, `Simulated connection: downloads (+${downloadsInc}), active connections (+${activeInc})`);
  saveData(data);
  res.json({ metrics: data.metrics, logs: data.logs });
});

app.post('/api/metrics/toggle-health', (req, res) => {
  const data = loadData();
  const states = ["optimal", "maintenance", "critical"];
  const currIdx = states.indexOf(data.metrics.systemHealth);
  const nextIdx = (currIdx + 1) % states.length;
  data.metrics.systemHealth = states[nextIdx];
  
  addLog(data.logs, `System status altered to: ${data.metrics.systemHealth.toUpperCase()}`);
  saveData(data);
  res.json({ metrics: data.metrics, logs: data.logs });
});

app.get('/api/users', (req, res) => {
  const data = loadData();
  res.json(data.users);
});

app.post('/api/users', (req, res) => {
  const data = loadData();
  const newUser = req.body;
  
  if (!newUser.userName || !newUser.phoneNumber) {
    return res.status(400).json({ error: "Missing required fields" });
  }
  
  // Clean duplicates
  data.users = data.users.filter(u => u.phoneNumber !== newUser.phoneNumber);
  
  const formattedUser = {
    phoneNumber: newUser.phoneNumber,
    role: newUser.role || "student",
    userName: newUser.userName,
    userEmail: newUser.userEmail || "",
    dietaryPreference: newUser.dietaryPreference || "any",
    hostelName: newUser.hostelName || "",
    status: "active",
    registrationDate: new Date().toISOString().split('T')[0]
  };
  
  data.users.unshift(formattedUser);
  addLog(data.logs, `Registered new ${formattedUser.role} account: ${formattedUser.userName}`);
  saveData(data);
  res.json(formattedUser);
});

app.put('/api/users/:phoneNumber/toggle-status', (req, res) => {
  const data = loadData();
  const phone = req.params.phoneNumber;
  const user = data.users.find(u => u.phoneNumber === phone);
  
  if (!user) {
    return res.status(404).json({ error: "User not found" });
  }
  
  user.status = user.status === "active" ? "suspended" : "active";
  addLog(data.logs, `Account status of ${user.userName} toggled to ${user.status.toUpperCase()}`);
  saveData(data);
  res.json(user);
});

app.delete('/api/users/:phoneNumber', (req, res) => {
  const data = loadData();
  const phone = req.params.phoneNumber;
  const user = data.users.find(u => u.phoneNumber === phone);
  
  if (!user) {
    return res.status(404).json({ error: "User not found" });
  }
  
  data.users = data.users.filter(u => u.phoneNumber !== phone);
  addLog(data.logs, `Purged ${user.role} account: ${user.userName}`);
  saveData(data);
  res.json({ success: true, message: "User deleted successfully" });
});

app.get('/api/messes', (req, res) => {
  const data = loadData();
  res.json(data.messes);
});

app.post('/api/messes', (req, res) => {
  const data = loadData();
  const newMess = req.body;
  
  if (!newMess.name || !newMess.ownerId) {
    return res.status(400).json({ error: "Missing required fields" });
  }
  
  const formattedMess = {
    messId: newMess.name.toLowerCase().replace(/[^a-z0-9]/g, '_'),
    ownerId: newMess.ownerId,
    name: newMess.name,
    description: newMess.description || "Campus canteen providing clean, daily dining services.",
    address: newMess.address || "Main campus square",
    contactNumber: newMess.contactNumber || "+91 99999 99999",
    breakfastTime: "07:30 AM - 09:30 AM",
    lunchTime: "12:30 PM - 02:30 PM",
    dinnerTime: "07:30 PM - 09:30 PM",
    cuisineTags: newMess.cuisineTags || "Veg, Indian",
    coverImageUrl: newMess.coverImageUrl || "https://images.unsplash.com/photo-1541832676-9b763b0239ab?w=600",
    status: newMess.status || "open",
    avgRating: 4.0,
    followerCount: 0,
    monthlyPrice: parseInt(newMess.monthlyPrice) || 3000
  };
  
  data.messes.unshift(formattedMess);
  addLog(data.logs, `Registered new canteen facility: ${formattedMess.name}`);
  saveData(data);
  res.json(formattedMess);
});

app.put('/api/messes/:messId', (req, res) => {
  const data = loadData();
  const messId = req.params.messId;
  const mess = data.messes.find(m => m.messId === messId);
  
  if (!mess) {
    return res.status(404).json({ error: "Mess not found" });
  }
  
  Object.assign(mess, req.body);
  addLog(data.logs, `Updated mess configuration: ${mess.name} (Status: ${mess.status.toUpperCase()})`);
  saveData(data);
  res.json(mess);
});

app.get('/api/feedback', (req, res) => {
  const data = loadData();
  res.json(data.feedback);
});

// Start listening
app.listen(PORT, () => {
  console.log(`Super Admin Web Dashboard running on http://localhost:${PORT}`);
});
