# Importing required libraries
import pandas as pd
import json
import re
from sklearn.model_selection import train_test_split
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.naive_bayes import MultinomialNB
from sklearn.metrics import accuracy_score
import sys  # For accepting command-line arguments


# Step 1: Load the JSONL data (reading line by line)
data = []
with open("data.jsonl", "r", encoding="utf-8") as f:
    for line in f:
        data.append(json.loads(line))

# Convert JSONL data to DataFrame
df = pd.DataFrame(data)



# Step 2: Data Preprocessing
# Function to clean the text data
def clean_text(text):
    # Remove non-alphanumeric characters and convert to lowercase
    text = re.sub(r'\W', ' ', str(text))
    text = text.lower()
    # Remove extra spaces
    text = re.sub(r'\s+', ' ', text).strip()
    return text

# Apply text cleaning to the 'input' column (assuming it contains the user queries)
df['cleaned_input'] = df['input'].apply(clean_text)

# Step 3: Split the dataset into training and testing (80% training, 20% testing)
X = df['cleaned_input']  # Features: user queries
y = df['response']       # Labels: corresponding responses

X_train, X_test, y_train, y_test = train_test_split(X, y, test_size=0.2, random_state=42)

# Step 4: Convert the text data into numerical features using TF-IDF
tfidf_vectorizer = TfidfVectorizer(max_features=5000)  # Limiting to 5000 features for efficiency

X_train_tfidf = tfidf_vectorizer.fit_transform(X_train)
X_test_tfidf = tfidf_vectorizer.transform(X_test)

# Step 5: Train the Naive Bayes model
nb = MultinomialNB()
nb.fit(X_train_tfidf, y_train)

# Step 6: Predict on the test set
y_pred = nb.predict(X_test_tfidf)

# Step 7: Evaluate the model
accuracy = accuracy_score(y_test, y_pred)
##print(f"Accuracy of Naive Bayes model: {accuracy * 100:.2f}%")

# Step 8: Show the top 3 classes with the highest probabilities for each test sample
probs = nb.predict_proba(X_test_tfidf)


# Step 6: Function to predict the top 3 responses for a given input
def predict_top_3(user_input):
    cleaned = clean_text(user_input)
    vectorized = tfidf_vectorizer.transform([cleaned])
    probabilities = nb.predict_proba(vectorized)[0]
    top_3 = sorted(zip(nb.classes_, probabilities), key=lambda x: x[1], reverse=True)[:3]

    result = []
    for i, (response, prob) in enumerate(top_3):
        result.append(f"{response}")
    return json.dumps(result)  # Return as a JSON string
# Step 7: Main block to accept command-line arguments
if __name__ == "__main__":
    if len(sys.argv) > 1:
        user_input = sys.argv[1]  # Accepting input from command-line argument
        top_3_responses = predict_top_3(user_input)
        print(top_3_responses)  # Print the JSON string directly
    else:
        print("No input provided. Please provide a query as an argument.")