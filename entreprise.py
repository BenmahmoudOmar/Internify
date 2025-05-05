import pandas as pd
import sys
import joblib
from sklearn.preprocessing import MinMaxScaler, LabelEncoder

# Charger modèle et transformateur
model = joblib.load('Regression_model.pkl')
poly = joblib.load('poly.pkl')

# Charger le dataset
df = pd.read_csv('company.csv')


le_name = LabelEncoder()

df['name'] = le_name.fit_transform(df['name'])

# Entrée utilisateur
input_name = sys.argv[1]
encoded_name = le_name.transform([input_name])[0]
row = df[df['name'] == encoded_name][['ratings', 'review_count', 'hq']]


# Prédiction
X_poly = poly.transform(row)
prediction = model.predict(X_poly)[0]


print(round(prediction, 2))
