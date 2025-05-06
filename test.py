import pandas as pd
import numpy as np
import joblib

# Charger le modèle (si nécessaire plus tard)
model = joblib.load('user_agent/user_anomaly.joblib')

# Charger les encodeurs (dictionnaire : nom_colonne -> LabelEncoder)
encoders = joblib.load('user_agent/label_encoders.joblib')

# Charger le dataset
df = pd.read_csv('user_agent/user_agent_cleaned.csv')

# Récupérer la dernière ligne
last_row = df.iloc[-1:].copy()

# Colonnes à encoder (sauf celles qu’on veut traiter autrement)
columns = df.columns.tolist()
for col in columns:
	if col == 'browserVersion':
		# Exemple : "109.0.1" → 109
		last_row[col] = int(str(last_row[col].values[0]).split('.')[0])
	elif col == 'clientIp':
		# Exemple : "196.203.40.5" → "196"
		ip_first_segment = str(last_row[col].values[0]).split('.')[0]
		le = encoders[col]
		if ip_first_segment in le.classes_:
			encoded_value = le.transform([ip_first_segment])[0]
		else:
			# Ajouter la nouvelle valeur inconnue aux classes
			le.classes_ = np.append(le.classes_, ip_first_segment)
			encoded_value = le.transform([ip_first_segment])[0]
		last_row[col] = encoded_value
	elif col in encoders:
		le = encoders[col]
		original_value = last_row[col].values[0]
		if original_value in le.classes_:
			encoded_value = le.transform([original_value])[0]
		else:
			le.classes_ = np.append(le.classes_, original_value)
			encoded_value = le.transform([original_value])[0]
		last_row[col] = encoded_value

# Remplacer la dernière ligne dans le DataFrame
df.iloc[-1] = last_row.iloc[0]

# Réécrire le fichier CSV
df.to_csv('user_agent/user_agent_cleaned.csv', index=False)

print("Dernière ligne encodée (avec version navigateur et IP ajustées) et sauvegardée avec succès.")
