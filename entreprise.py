import pandas as pd
import sys
import joblib

# Charger les composants
model = joblib.load('ScoreEn/Regression_model.pkl')
poly = joblib.load('ScoreEn/poly.pkl')
scaler = joblib.load('ScoreEn/scaler_minmax.pkl')

# Charger le fichier CSV
df = pd.read_csv('ScoreEn/company.csv')

# Lire le nom de l’entreprise passé en argument
input_name = sys.argv[1]

# Trouver la ligne correspondante
match = df[df['name'] == input_name]
if match.empty:
    print("Entreprise introuvable.")
    sys.exit()
# Vérification des valeurs de 'ratings'
if (match['ratings'] > 5).any():
    raise ValueError("Erreur : Certaines valeurs de 'ratings' sont supérieures à 5. Veuillez corriger les données.")

# Extraire l’index
idx = match.index[0]


# Extraire les colonnes utiles
row = df.loc[idx, ['ratings', 'review_count']].to_frame().T

# Appliquer la normalisation
scaled = scaler.transform(row)

# Créer un DataFrame avec les colonnes normalisées
scaled_df = pd.DataFrame(scaled, columns=['ratings', 'review_count'])

# Appliquer la transformation polynomiale
X_poly = poly.transform(scaled_df)

# Prédiction
prediction = model.predict(X_poly)[0]

prediction = min(model.predict(X_poly)[0], 100)

# Afficher le score prédit
print(round(prediction, 2))
