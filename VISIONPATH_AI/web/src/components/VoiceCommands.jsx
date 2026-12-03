
import React, { useState } from "react";

const commands = {
  dashboard: "dashboard",
  users: "users",
  activity: "activity",
  locations: "locations",
  detections: "detections",
  emergency: "emergency",
  status: "status",
};

export default function VoiceCommands() {
  const [message, setMessage] = useState("Click the microphone and speak");
  const [listening, setListening] = useState(false);

  function startListening() {
    const SpeechRecognition =
      window.SpeechRecognition || window.webkitSpeechRecognition;

    if (!SpeechRecognition) {
      setMessage("Voice recognition is not supported in this browser.");
      return;
    }

    const recognition = new SpeechRecognition();
    recognition.lang = "en-IN";
    recognition.continuous = false;
    recognition.interimResults = false;

    recognition.onstart = () => {
      setListening(true);
      setMessage("Listening... Say a page name");
    };

    recognition.onresult = (event) => {
      const spokenText = event.results[0][0].transcript.toLowerCase();
      const page = Object.keys(commands).find((name) =>
        spokenText.includes(name)
      );

      if (page) {
        window.location.hash = `#/${commands[page]}`;
        setMessage(`Opening ${page}`);
      } else {
        setMessage(`Command not recognised: ${spokenText}`);
      }
    };

    recognition.onerror = () => {
      setMessage("Could not hear you. Please try again.");
    };

    recognition.onend = () => {
      setListening(false);
    };

    recognition.start();
  }

  return (
    <section className="voice-commands" aria-label="Voice navigation">
      <button onClick={startListening} disabled={listening}>
        {listening ? "Listening..." : "🎙️ Voice Navigation"}
      </button>
      <p role="status" aria-live="polite">{message}</p>
    </section>
  );
}
