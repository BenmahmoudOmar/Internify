import pandas as pd
import json
import re
import matplotlib.pyplot as plt
from sklearn.model_selection import train_test_split
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.naive_bayes import MultinomialNB
from sklearn.metrics import accuracy_score, classification_report, confusion_matrix
import seaborn as sns

# -------------------------------
# Step 1: Load and Inspect Dataset
# -------------------------------
data = []
with open("data.jsonl", "r", encoding="utf-8") as f:
    for line in f:
        data.append(json.loads(line))

df = pd.DataFrame(data)
print("Sample of raw data:")
print(df.head())

print("\nBasic Dataset Info:")
print(df.info())

print("\nClass Distribution:")
print(df['category'].value_counts())
# -------------------------------
# Step 2: Visualizations
# -------------------------------


# Visualiser la distribution des catégories
plt.figure(figsize=(10, 6))
sns.countplot(data=df, x='category', order=df['category'].value_counts().index, palette="viridis")
plt.title("Distribution des catégories")
plt.xticks(rotation=45)
plt.tight_layout()
plt.show()

# -------------------------------
# Step 3: Data Cleaning
# -------------------------------
def clean_text(text):
    text = re.sub(r'\W', ' ', str(text))  # Remove special characters
    text = text.lower()                   # Convert to lowercase
    text = re.sub(r'\s+', ' ', text).strip()  # Remove extra spaces
    return text

df['cleaned_input'] = df['input'].apply(clean_text)



# -------------------------------
# Step 4: Feature & Label Prep
# -------------------------------
X = df['cleaned_input']
y = df['category']

# Split into train/test sets
X_train, X_test, y_train, y_test = train_test_split(
    X, y, test_size=0.2, random_state=42, stratify=y
)

print(f"\nTraining samples: {len(X_train)}")
print(f"Testing samples: {len(X_test)}")

# -------------------------------
# Step 5: TF-IDF Vectorization
# -------------------------------
tfidf = TfidfVectorizer(max_features=1500)
X_train_tfidf = tfidf.fit_transform(X_train)
X_test_tfidf = tfidf.transform(X_test)



# -------------------------------
# Step 6: Model Training
# -------------------------------
#text classification

model = MultinomialNB()
model.fit(X_train_tfidf, y_train)

# -------------------------------
# Step 7: Evaluation
# -------------------------------
y_pred = model.predict(X_test_tfidf)
accuracy = accuracy_score(y_test, y_pred)
print(f"\nAccuracy: {accuracy * 100:.2f}%\n")

print("Classification Report:")
print(classification_report(y_test, y_pred, zero_division=0))


