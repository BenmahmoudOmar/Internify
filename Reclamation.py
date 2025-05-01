import pandas as pd
import json
import re
import matplotlib.pyplot as plt
from sklearn.model_selection import train_test_split
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.naive_bayes import MultinomialNB
import sys
from sklearn.metrics.pairwise import cosine_similarity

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

# -------------------------------
# Step 2: Visualizations
# -------------------------------


# -------------------------------
# Step 3: Data Cleaning
# -------------------------------
# Supprimer les doublons sur les colonnes utiles (input + response + category)
df = df.drop_duplicates(subset=['input', 'response', 'category'])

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

# -------------------------------
# Step 5: TF-IDF Vectorization
# -------------------------------
#It turns text into numbers ( words into numbers)
tfidf = TfidfVectorizer(max_features=1500)
X_train_tfidf = tfidf.fit_transform(X_train)
X_test_tfidf = tfidf.transform(X_test)



# -------------------------------
# Step 6: Model Training
# -------------------------------
model = MultinomialNB()
model.fit(X_train_tfidf, y_train)


# Prediction Probabilities
probs = model.predict_proba(X_test_tfidf)

def predict_top_3(user_input):
    # Nettoyer l'entrée utilisateur
    cleaned = clean_text(user_input)

    # Transformer l'entrée utilisateur en vecteur TF-IDF
    user_vec = tfidf.transform([cleaned])

    # Prédire les probabilités de chaque catégorie
    probabilities = model.predict_proba(user_vec)[0]

    # Trouver la catégorie avec la probabilité la plus élevée
    best_category_index = probabilities.argmax()
    best_category = model.classes_[best_category_index]

    # Filtrer les réponses correspondant à la meilleure catégorie
    category_responses = df[df['category'] == best_category]['response'].drop_duplicates().values

    # Nettoyer toutes les réponses de cette catégorie
    cleaned_responses = [clean_text(resp) for resp in category_responses]

    # Transformer les réponses en vecteurs TF-IDF
    response_vecs = tfidf.transform(cleaned_responses)

    # Calculer la similarité cosinus entre l'entrée utilisateur et toutes les réponses
    similarities = cosine_similarity(user_vec, response_vecs)[0]

    # Trouver les indices des 3 réponses les plus similaires
    top_3_indices = similarities.argsort()[-3:][::-1]

    # Préparer le résultat final
    result = []
    for i in top_3_indices:
        result.append(category_responses[i])


    return json.dumps(result, indent=2)  # ✅ Bien placé à l'intérieur de la fonction

# CLI support


if __name__ == "__main__":
    if len(sys.argv) > 1:
        user_input = sys.argv[1]
        print(predict_top_3(user_input))
    else:
        print("Please provide an input string as an argument.")
