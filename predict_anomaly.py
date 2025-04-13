import pandas as pd
from sklearn.preprocessing import LabelEncoder
from sklearn.preprocessing import MinMaxScaler

# 📌 Charger les données JSON
data = pd.read_json("user_agent_info.json")

# 🚀 1️⃣ TRAITEMENT DES VALEURS MANQUANTES
data.fillna("Unknown", inplace=True)

# 🚀 2️⃣ ENCODAGE DES VARIABLES CATÉGORIQUES
label_encoders = {}
categorical_columns = ["browserName", "deviceName", "clientIp", "Username", "userAgentString", "browserVersion", "deviceType", "osName", "osVersion"]

for col in categorical_columns:
	label_encoders[col] = LabelEncoder()
	data[col] = label_encoders[col].fit_transform(data[col])

# 🚀 3️⃣ AJOUTER UNE COLONNE DE TIMESTAMP (si elle n'existe pas déjà)
data["timestamp"] = pd.to_datetime("now")

# 🚀 4️⃣ CONVERTIR LE TIMESTAMP EN SECONDES
data["timestamp_seconds"] = data["timestamp"].astype(int) / 10**9  # Convert to seconds

# 🚀 5️⃣ NORMALISER LE TIMESTAMP ENTRE 0 ET 1
scaler = MinMaxScaler()
data["timestamp_normalized"] = scaler.fit_transform(data[["timestamp_seconds"]])

# 🚀 6️⃣ IDENTIFIER LES ANOMALIES POUR LES LIGNES CONSÉCUTIVES
anomalies = []

for i in range(1, len(data)):
	# Compare la ligne actuelle avec la ligne précédente
	if (data["browserName"][i] == data["browserName"][i-1] and
			data["deviceName"][i] == data["deviceName"][i-1] and
			data["clientIp"][i] == data["clientIp"][i-1]):
		# La deuxième ligne consécutive reçoit l'anomalie 0
		anomalies.append(0)
	else:
		# La première ligne ou la ligne différente reçoit l'anomalie 1
		anomalies.append(1)

# Ajouter l'anomalie pour la première ligne (qui n'a pas de ligne précédente pour comparaison)
anomalies.insert(0, 1)

# Ajouter la colonne d'anomalies au dataframe
data["Anomaly"] = anomalies

# 📌 Convertir les résultats en JSON
result_json = data[["browserName", "deviceName", "clientIp", "Username", "userAgentString", "browserVersion", "deviceType", "osName", "osVersion", "timestamp_normalized", "Anomaly"]].to_dict(orient="records")

# ✅ Affichage des anomalies détectées
print(result_json)
