from transformers import pipeline
import numpy as np
import speech_recognition as sr
import grpc
from generated import speech_pb2_grpc
from generated import speech_pb2

def main():
    with grpc.insecure_channel("localhost:8000") as channel:
        speech_service = speech_pb2_grpc.SpeechServiceStub(channel)
        speech_service.Ping(speech_pb2.PingRequest())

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
                request = speech_pb2.SpeechRequest(speech=output['text'])
                try:
                    speech_service.Speech(request)
                except:
                    print("An exception occurred")


if __name__ == "__main__":
    main()