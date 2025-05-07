import pandas as pd
import sys
import joblib

# Charger les composants
model = joblib.load('ScoreEn/Regression_model.pkl')
poly = joblib.load('ScoreEn/poly.pkl')
scaler = joblib.load('ScoreEn/scaler_minmax.pkl')

# Lire les arguments passés : nom, note, nombre d'avis
if len(sys.argv) != 4:
    print("Utilisation : script.py <name> <ratings> <review_count>")
    sys.exit()

input_name = sys.argv[1]
try:
    input_ratings = float(sys.argv[2])
    input_review_count = float(sys.argv[3])
except ValueError:
    print("Erreur : 'ratings' et 'review_count' doivent être des nombres.")
    sys.exit()

# Vérification des valeurs de 'ratings'
if input_ratings > 5:
    raise ValueError("Erreur : La valeur de 'ratings' ne doit pas dépasser 5.")

# Construire un DataFrame à partir des entrées
row = pd.DataFrame([{
    'name': input_name,
    'ratings': input_ratings,
    'review_count': input_review_count
}])

# Extraire uniquement les colonnes nécessaires pour le modèle
features = row[['ratings', 'review_count']]

# Appliquer la normalisation
scaled = scaler.transform(features)

# Créer un DataFrame avec les colonnes normalisées
scaled_df = pd.DataFrame(scaled, columns=['ratings', 'review_count'])

# Appliquer la transformation polynomiale
X_poly = poly.transform(scaled_df)

# Prédiction
prediction = min(model.predict(X_poly)[0], 100)

# Afficher le score prédit
print(round(prediction, 2))
