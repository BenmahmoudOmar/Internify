import pandas as pd
import numpy as np
from sklearn.ensemble import RandomForestClassifier
from sklearn.preprocessing import LabelEncoder
from sklearn.metrics import accuracy_score, f1_score, classification_report
from sklearn.model_selection import train_test_split
from imblearn.over_sampling import SMOTE  # For balancing the dataset
from sklearn.metrics import confusion_matrix
import matplotlib.pyplot as plt
import seaborn as sns


# Load your data
df = pd.read_json('user_agent_info.json')

# 🔧 Extract only the major version from browserVersion (e.g., "110.0.1587.56" → 110)
df['browserVersion'] = df['browserVersion'].apply(lambda x: int(str(x).split('.')[0]))


plt.figure(figsize=(12, 6))
df['browserName'].value_counts().plot(kind='bar', color='skyblue')
plt.title("Distribution des navigateurs (browserName)")
plt.xlabel("Navigateur")
plt.ylabel("Nombre de connexions")
plt.xticks(rotation=45)
plt.tight_layout()
plt.show()

plt.figure(figsize=(12, 6))
df['deviceType'].value_counts().plot(kind='bar', color='orange')
plt.title("Distribution des types d'appareils (deviceType)")
plt.xlabel("Type d'appareil")
plt.ylabel("Nombre de connexions")
plt.xticks(rotation=45)
plt.tight_layout()
plt.show()


# Encode categorical variables into numeric format using LabelEncoder
# 🔁 Replace missing values with "unknown"

encoders = {}
for col in ['browserName', 'deviceName', 'deviceType', 'osName', 'osVersion', 'clientIp']:
	le = LabelEncoder()
	df[col] = le.fit_transform(df[col])
	encoders[col] = le
	df[col] = df[col].fillna("unknown")



# Add 'Anomaly' label using per-user logic
df['Anomaly'] = 0
baseline_map = {}

baseline_map = {}  # Maps user → list of known feature sets

for idx, row in df.iterrows():
	user = row['Username']
	features = row[['browserName', 'deviceName', 'deviceType', 'osName', 'osVersion', 'clientIp']].values

	if user not in baseline_map:
		# First time seeing this user → no anomaly
		baseline_map[user] = [features]
		df.at[idx, 'Anomaly'] = 0
	else:
		known_profiles = baseline_map[user]
		match_found = False

		# Compare with all known profiles
		for baseline in known_profiles:
			diff_count = np.sum(features != baseline)
			if diff_count < 2:
				match_found = True
				break

		if match_found:
			df.at[idx, 'Anomaly'] = 0
		else:
			df.at[idx, 'Anomaly'] = 1
			baseline_map[user].append(features)  # Learn this new environment



# Prepare features and target
feature_cols = ['browserName', 'browserVersion', 'deviceName', 'deviceType', 'osName', 'osVersion', 'clientIp']
X = df[feature_cols]
y = df['Anomaly']
print(X)
print(y)
# ⚖️ Balance the dataset using SMOTE
# data preprocessing technique
smote = SMOTE(random_state=42)
X_resampled, y_resampled = smote.fit_resample(X, y)



# Split into train/test sets
X_train, X_test, y_train, y_test = train_test_split(X_resampled, y_resampled, test_size=0.2, random_state=42)

# 🔍 Train a Random Forest classifier
#100 decision trees
clf = RandomForestClassifier(n_estimators=100, random_state=42)
clf.fit(X_train, y_train)

# Predict and evaluate
y_pred = clf.predict(X_test)
accuracy = accuracy_score(y_test, y_pred)
f1 = f1_score(y_test, y_pred)

# 🖨️ Output results
print(f"✅ Supervised Accuracy: {accuracy:.2f}")
print(f"✅ Supervised F1 Score: {f1:.2f}")
print(classification_report(y_test, y_pred))




# 📊 Matrice de confusion
cm = confusion_matrix(y_test, y_pred)
print("📊 Matrice de confusion :")
print(cm)

# 🧾 Interprétation :
# cm[0,0] = Vrai négatif (TN)  : Anomalie = 0 prédit comme 0 → bon comportement correctement identifié
# cm[0,1] = Faux positif (FP)  : Anomalie = 0 prédit comme 1 → comportement normal détecté à tort comme anomalie
# cm[1,0] = Faux négatif (FN)  : Anomalie = 1 prédit comme 0 → anomalie non détectée (mauvais)
# cm[1,1] = Vrai positif (TP)  : Anomalie = 1 prédit comme 1 → vraie anomalie bien détectée

