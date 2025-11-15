from transformers import pipeline
import numpy as np
import speech_recognition as sr

def main():
    model = pipeline("automatic-speech-recognition", "NbAiLabBeta/nb-whisper-base")
    recognizer = sr.Recognizer()
    with sr.Microphone(sample_rate=16000) as source:

        recognizer.adjust_for_ambient_noise(source)

        print("Say something in norwegian!")
        while True:
            audio = recognizer.listen(source)
            audio_raw = audio.get_raw_data()
            print("processing phrase ...")
            audio_np = np.frombuffer(audio_raw, dtype=np.int16).astype(np.float32) / 32768.0
            output = model(audio_np, generate_kwargs={'num_beams': 5, 'task': 'transcribe', 'language': 'no'})
            print("phrase result: ", output)


if __name__ == "__main__":
    main()