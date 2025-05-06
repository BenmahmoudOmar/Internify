import pandas as pd
import numpy as np
import sys
import joblib
import json

# Charger le modèle
model = joblib.load('user_agent/user_anomaly.joblib')

# Charger les encodeurs
encoders = joblib.load('user_agent/label_encoders.joblib')

# Charger le dataset nettoyé
df = pd.read_csv('user_agent/user_agent_cleaned.csv')

# Lire le nom d'utilisateur passé en argument
input_name = sys.argv[1]

# Vérifier et encoder le nom d'utilisateur
if input_name not in encoders['Username'].classes_:
	print(f"Nom d'utilisateur inconnu : {input_name}")
	sys.exit()

encoded_username = encoders['Username'].transform([input_name])[0]

# Chercher les lignes correspondantes à cet utilisateur
user_rows = df[df['Username'] == encoded_username]

if user_rows.empty:
	print("Aucune donnée trouvée pour cet utilisateur.")
	sys.exit()

# Prendre la dernière ligne
last_row = user_rows.iloc[-1:].copy()

# Supprimer les colonnes inutiles
last_row = last_row.drop(columns=['Anomaly'])

# Prédire l'anomalie
prediction = model.predict(last_row)

# Ajouter le résultat
last_row['Anomaly'] = prediction[0]

# Convertir en JSON
result_json = last_row.to_dict(orient='records')[0]
print(json.dumps(result_json, indent=4))
