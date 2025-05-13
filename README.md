#Esprit_school_of_engineering

💬 Intelligent Messaging Module – Backend (Spring Boot)
This module is part of the Intelligent Internship Platform and handles all backend logic for real-time communication, data analysis, and smart notifications. Built using Spring Boot and MySQL, it supports secure, feature-rich messaging between users.

🚀 Features
📨 Real-Time Messaging
- Full CRUD operations on messages (Create, Read, Update, Delete)
- Instant message delivery using WebSocket (STOMP over SockJS)
- Dynamic read/unread status updates when messages are opened

📎 Attachments & Media
- Support for text, image, PDF, and voice messages
- Voice messages can be recorded and sent, playable directly from chat
- Files are validated by type and size, then securely stored and retrieved
- All messages are classified by type, and stats are updated in real time

📌 Message Interaction
- Pin messages to highlight key content—always visible at the top
- Search/filter messages by keyword or date range
- Mark conversations as favorite, reflected instantly in sort order
- Conversations sorted by favorite status and latest activity

🔔 Notification System
- Real-time in-app alerts when a message is received
- Notification control per conversation—users can enable/disable them

📊 Analytics & Statistics
- Total messages sent/received per user
- Unread message count per conversation (updated live)
- Average number of messages per conversation
- Time delay between exchanged messages calculated and displayed (hh:mm:ss)

🧠 Smart Conversation Management
- Start new conversations via email
- Delete conversations in real time (removed from view)
- All conversation-related data syncs instantly with the frontend

🔬 Recommendation Engine
- While not part of this exact module, this backend integrates with a custom recommendation system designed using internal research. It suggests the most relevant user profiles based on:
  - Number of mutual friends
  - Activity levels (message frequency, interaction history)

🛠️ Tech Stack
- Backend Framework: Spring Boot (Java)
- Database: MySQL
- Real-Time Communication: STOMP over WebSocket (via SockJS)
- Notifications: In-app WebSocket-based alerting
- Search & Stats: Dynamic querying and custom aggregation logic
