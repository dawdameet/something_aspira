from flask import Flask, request, jsonify
from SmartFormVerifier import SmartFormVerifier
import os

app = Flask(__name__)
verifier = SmartFormVerifier()

@app.route("/ocr", methods=["POST"])
def ocr():
    if 'file' not in request.files:
        return jsonify({"status": "ERROR", "message": "No file part"}), 400
    
    file = request.files['file']
    if file.filename == '':
        return jsonify({"status": "ERROR", "message": "No selected file"}), 400

    if file:
        # Save the file temporarily
        filepath = os.path.join("temp_image.jpg")
        file.save(filepath)

        # Get the rest of the data
        agent_data = {
            "patient_name": request.form.get("patient_name", ""),
            "age": request.form.get("age", ""),
            "gender": request.form.get("gender", ""),
            "test": request.form.get("test", "")
        }

        # Process the image
        report = verifier.generate_confidence_report(filepath, agent_data, verbose=True)

        # Clean up the temp file
        os.remove(filepath)

        return jsonify(report)

if __name__ == "__main__":
    app.run(host="0.0.0.0", port=5000)
