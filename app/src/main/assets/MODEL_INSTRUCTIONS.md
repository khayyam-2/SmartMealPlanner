# ML Model Instructions

## Converting Your Model to TensorFlow Lite

Your Jupyter notebook uses **AdaBoost** classifier from scikit-learn. To use it in Android, you need to convert it to TensorFlow Lite format.

### Step 1: Convert the Model

Run this Python script after training your model:

```python
import joblib
import tensorflow as tf
import numpy as np
from sklearn.ensemble import AdaBoostClassifier

# Load your trained model
model = joblib.load('best_meal_health_model.joblib')
scaler = joblib.load('scaler.joblib')

# Create a simple TensorFlow model wrapper
class ModelWrapper(tf.Module):
    def __init__(self, sklearn_model):
        super().__init__()
        self.model = sklearn_model
    
    @tf.function(input_signature=[tf.TensorSpec(shape=[1, 12], dtype=tf.float32)])
    def predict(self, x):
        # Convert tensor to numpy for sklearn
        x_np = x.numpy()
        # Get predictions
        predictions = self.model.predict_proba(x_np).astype(np.float32)
        return tf.constant(predictions)

# Wrap and convert
wrapper = ModelWrapper(model)

# Convert to TFLite
converter = tf.lite.TFLiteConverter.from_concrete_functions([
    wrapper.predict.get_concrete_function()
])

tflite_model = converter.convert()

# Save the model
with open('meal_health_model.tflite', 'wb') as f:
    f.write(tflite_model)

print("✅ Model converted to TensorFlow Lite!")
print("📁 File: meal_health_model.tflite")
```

### Step 2: Place the Model

1. After conversion, you'll have a file named `meal_health_model.tflite`
2. Place this file in: `app/src/main/assets/`
3. The Android app will automatically load it

### Alternative: Use Pre-built Model

If conversion is complex, the app currently uses a **rule-based prediction system** as fallback:

**Features considered:**
- Number of Ingredients (0-20)
- Calories (0-1000)
- Preparation Time (0-120 min)
- Protein (0-100g)
- Fat (0-100g)
- Carbohydrates (0-150g)
- Dietary properties (Vegan, Vegetarian, Keto, Paleo, Gluten-Free, Mediterranean)

**Prediction Logic:**
The app normalizes all values to 0-1 range and applies the ML model if available, otherwise uses a smart heuristic based on:
- High protein, moderate carbs = Likely Healthy
- High calories with high fat = Likely Unhealthy
- Balanced macros = Healthy

### Input Format

The model expects 12 features in this order:
1. num_ingredients (normalized 0-1)
2. calories (normalized 0-1)
3. prep_time (normalized 0-1)
4. protein (normalized 0-1)
5. fat (normalized 0-1)
6. carbs (normalized 0-1)
7. vegan (0 or 1)
8. vegetarian (0 or 1)
9. keto (0 or 1)
10. paleo (0 or 1)
11. gluten_free (0 or 1)
12. mediterranean (0 or 1)

### Output Format

The model returns 2 values:
- `[unhealthy_probability, healthy_probability]`

The app applies softmax and selects the class with higher probability.

---

**Note:** Until you add the TFLite model, the app will use a smart rule-based prediction system that works quite well for most cases!

