🚀 Features

🧩 Offer Management
Full CRUD operations for managing job offers

Entity relationships: Offers are linked to User, Application, and Comment entities

Scheduled Task: Automatically deletes expired offers daily at midnight to keep the system clean

PDF Generation: Enables export of offer details as downloadable PDF files

Pagination Support: Offers listing includes page-by-page navigation for performance and usability

Dynamic Search: Real-time filtering based on title or category

Web Scraping Integration: Extracts company information (name, phone, location, about) from URLs found in offer descriptions and stores it in a .txt file

Best Offer Analytics: Highlights the top-performing offer in the last 30 days based on metrics like number of applications and engagement

📥 Application Management
Full CRUD operations for job applications

Includes fields such as: status, CV path, motivation letter, post date, skills, experience, cv_score, and accepted

Entity relationships: Applications are associated with User and Offer

AI-Powered Acceptance Prediction:

Extracts skills and CV score from uploaded CV PDFs

Computes features like skill match ratio and experience level

Uses a trained machine learning model (RandomForestClassifier) to predict whether an application is likely to be accepted

Returns a match score and acceptance prediction

💬 Comment Management
Full CRUD operations for comments on offers

Each comment includes: content, creation date, sentiment, report count

Sentiment Analysis (via Apilayer API): Automatically labels comments as positive, neutral, or negative

Bad Word Filtering: Validates content against a list of offensive terms before accepting a comment

User Restrictions: Temporarily blocks users from commenting for 3 days if their last comment had negative sentiment

Reporting System:

Users can report inappropriate comments

Comments with more than 3 reports are automatically hidden

Tracks reportCount and reportedByUsers in the database

🛠️ Tech Stack

Backend Framework: Spring Boot (Java)

Database: MySQL

PDF Handling: Apache PDFBox (for reading CVs and generating offer PDFs)

AI/ML: Python (Flask API serving a RandomForestClassifier model)

External APIs:

Apilayer Sentiment Analysis API for comment moderation

Automation: Spring’s @Scheduled tasks for periodic maintenance

Notifications: (Extendable with SMS/Email alerts for key events)
