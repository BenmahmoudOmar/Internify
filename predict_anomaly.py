import pandas as pd
import numpy as np
from sklearn.ensemble import RandomForestClassifier
from sklearn.preprocessing import LabelEncoder
from sklearn.model_selection import train_test_split
from imblearn.over_sampling import SMOTE

# Load data
df = pd.read_json('user_agent_info.json')

# Extract major browser version (e.g., "110.0.1587.56" → 110)
df['browserVersion'] = df['browserVersion'].apply(lambda x: int(str(x).split('.')[0]))

# Label encode categorical features
# 🔁 Replace missing values with "unknown"

encoders = {}
for col in ['browserName', 'deviceName', 'deviceType', 'osName', 'osVersion', 'clientIp']:
	le = LabelEncoder()
	df[col] = le.fit_transform(df[col])
	encoders[col] = le
	df[col] = df[col].fillna("unknown")


# Ajouter une colonne 'Anomaly' initialisée à 0
df['Anomaly'] = 0

baseline_map = {}  # Dictionnaire pour stocker les environnements connus par utilisateur

for idx, row in df.iterrows():
	user = row['Username']

	# Extraire les caractéristiques du login
	features = row[['browserName', 'deviceName', 'deviceType', 'osName', 'osVersion', 'clientIp']].values

	if user not in baseline_map:
		# ✅ Premier login de l'utilisateur → considéré comme normal
		baseline_map[user] = [features]  # Enregistrer ce profil comme référence
		df.at[idx, 'Anomaly'] = 0
	else:
		# 🔍 L'utilisateur a déjà des connexions précédentes
		known_profiles = baseline_map[user]
		match_found = False  # Pour vérifier si on retrouve un environnement similaire

		# Comparer ce login avec tous les profils connus
		for baseline in known_profiles:
			diff_count = np.sum(features != baseline)  # Compter les différences
			if diff_count < 2:
				# ✅ Profil similaire trouvé → pas une anomalie
				match_found = True
				break

		if match_found:
			df.at[idx, 'Anomaly'] = 0  # Pas une anomalie
		else:
			df.at[idx, 'Anomaly'] = 1  # 🚨 Nouvel environnement → anomalie détectée
			baseline_map[user].append(features)  # Apprendre ce nouveau profil pour l'avenir

# Prepare data
feature_cols = ['browserName', 'browserVersion', 'deviceName', 'deviceType', 'osName', 'osVersion', 'clientIp']
X = df[feature_cols]
y = df['Anomaly']

#  génère artificiellement de nouveaux exemples pour la classe minoritaire dans notre cas anomaie 0
smote = SMOTE(random_state=42)
X_resampled, y_resampled = smote.fit_resample(X, y)

# Train/test split
X_train, X_test, y_train, y_test = train_test_split(X_resampled, y_resampled, test_size=0.2, random_state=42)

# Train Random Forest
clf = RandomForestClassifier(n_estimators=100, random_state=42)
clf.fit(X_train, y_train)

# 📌 Convertir les résultats en JSON
result_json = df[["browserName", "deviceName", "clientIp", "Anomaly"]].tail(10).to_dict(orient="records")

# ✅ Affichage des anomalies détectées
print(result_json)
