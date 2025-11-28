from flask import Flask, request, jsonify
import os
from werkzeug.utils import secure_filename
from CODEAI_ASPIRA_1 import SmartFormVerifier

app = Flask(__name__)
verifier = SmartFormVerifier()

UPLOAD_FOLDER = 'uploads'
if not os.path.exists(UPLOAD_FOLDER):
    os.makedirs(UPLOAD_FOLDER)

app.config['UPLOAD_FOLDER'] = UPLOAD_FOLDER

@app.route('/ocr', methods=['POST'])
def ocr():
    if 'file' not in request.files:
        return jsonify({'error': 'No file part'}), 400
    file = request.files['file']
    if file.filename == '':
        return jsonify({'error': 'No selected file'}), 400
    if file:
        filename = secure_filename(file.filename)
        filepath = os.path.join(app.config['UPLOAD_FOLDER'], filename)
        file.save(filepath)

        agent_data = request.form.to_dict()
        
        report = verifier.generate_confidence_report(filepath, agent_data, verbose=True)

        return jsonify(report)

if __name__ == '__main__':
    app.run(host='0.0.0.0', port=5000)
