import React, { useState, useRef, useEffect, useCallback } from 'react';

interface VoskResult {
  partial?: string;
  text?: string;
}

const App: React.FC = () => {
  const [isRecording, setIsRecording] = useState(false);
  const [status, setStatus] = useState<'idle' | 'connecting' | 'connected' | 'error'>('idle');
  const [partialResult, setPartialResult] = useState('');
  const [history, setHistory] = useState<string[]>([]);
  
  const wsRef = useRef<WebSocket | null>(null);
  const audioContextRef = useRef<AudioContext | null>(null);
  const streamRef = useRef<MediaStream | null>(null);
  const processorRef = useRef<ScriptProcessorNode | null>(null);

  const stopRecording = useCallback(() => {
    setIsRecording(false);
    
    if (processorRef.current) {
      processorRef.current.disconnect();
      processorRef.current = null;
    }
    
    if (audioContextRef.current) {
      audioContextRef.current.close();
      audioContextRef.current = null;
    }
    
    if (streamRef.current) {
      streamRef.current.getTracks().forEach(track => track.stop());
      streamRef.current = null;
    }
    
    if (wsRef.current) {
      wsRef.current.close();
      wsRef.current = null;
    }
    
    setStatus('idle');
    setPartialResult('');
  }, []);

  const startRecording = async () => {
    try {
      setStatus('connecting');
      setPartialResult('');
      
      // 1. Setup Audio First
      let stream: MediaStream;
      try {
        stream = await navigator.mediaDevices.getUserMedia({ audio: true });
      } catch (err: any) {
        if (err.name === 'NotFoundError' || err.name === 'DevicesNotFoundError') {
          throw new Error('No microphone found. Please plug in a mic.');
        } else if (err.name === 'NotAllowedError' || err.name === 'PermissionDeniedError') {
          throw new Error('Microphone permission denied.');
        } else {
          throw err;
        }
      }

      if (stream.getAudioTracks().length === 0) {
        throw new Error('No audio tracks found in the microphone stream.');
      }
      
      streamRef.current = stream;

      const AudioContextClass = window.AudioContext || (window as any).webkitAudioContext;
      const audioContext = new AudioContextClass();
      audioContextRef.current = audioContext;

      // 2. Setup WebSocket
      const ws = new WebSocket('ws://localhost:8080/ws/v1/transcribe');
      wsRef.current = ws;

      ws.onopen = () => {
        setStatus('connected');
        setIsRecording(true);
      };

      ws.onmessage = (event) => {
        const data: VoskResult = JSON.parse(event.data);
        if (data.partial !== undefined) {
          setPartialResult(data.partial);
        } else if (data.text) {
          setHistory(prev => [...prev, data.text!]);
          setPartialResult('');
        }
      };

      ws.onclose = () => {
        if (isRecording) stopRecording();
      };

      ws.onerror = (err) => {
        console.error('WebSocket Error:', err);
        setStatus('error');
        stopRecording();
      };

      // 3. Setup Processing
      if (audioContext.state === 'suspended') {
        await audioContext.resume();
      }
      
      const source = audioContext.createMediaStreamSource(stream);
      
      // Use 4096 buffer size, 1 input channel, 1 output channel
      const processor = audioContext.createScriptProcessor(4096, 1, 1);
      processorRef.current = processor;

      processor.onaudioprocess = (e) => {
        if (ws.readyState !== WebSocket.OPEN) return;

        const inputData = e.inputBuffer.getChannelData(0);
        
        // Manual Resampling from browser rate (e.g. 48k) to 16k
        // Since we need exactly 16k for Vosk
        const targetSampleRate = 16000;
        const sourceSampleRate = audioContext.sampleRate;
        const ratio = sourceSampleRate / targetSampleRate;
        const newLength = Math.floor(inputData.length / ratio);
        const pcmData = new Int16Array(newLength);
        
        for (let i = 0; i < newLength; i++) {
          const offset = Math.floor(i * ratio);
          const sample = inputData[offset];
          const s = Math.max(-1, Math.min(1, sample));
          pcmData[i] = s < 0 ? s * 0x8000 : s * 0x7FFF;
        }
        
        ws.send(pcmData.buffer);
      };

      source.connect(processor);
      processor.connect(audioContext.destination);

    } catch (err: any) {
      console.error('Failed to start recording:', err);
      setPartialResult('Error: ' + (err.message || 'Unknown error'));
      setStatus('error');
      stopRecording();
    }
  };

  useEffect(() => {
    return () => {
      stopRecording();
    };
  }, [stopRecording]);

  return (
    <div className="max-w-4xl mx-auto p-8">
      <header className="mb-12 text-center">
        <h1 className="text-4xl font-bold bg-clip-text text-transparent bg-gradient-to-r from-blue-400 to-emerald-400 mb-4">
          Real-time Transcription
        </h1>
        <div className="flex items-center justify-center gap-2">
          <div className={`w-3 h-3 rounded-full ${
            status === 'connected' ? 'bg-emerald-500 shadow-[0_0_8px_rgba(16,185,129,0.6)]' : 
            status === 'connecting' ? 'bg-amber-500 animate-pulse' : 
            status === 'error' ? 'bg-red-500' : 'bg-slate-700'
          }`} />
          <span className="text-sm font-medium uppercase tracking-wider text-slate-400">
            {status}
          </span>
        </div>
      </header>

      <main className="space-y-8">
        <div className="flex justify-center">
          <button
            onClick={isRecording ? stopRecording : startRecording}
            className={`px-8 py-4 rounded-full font-bold text-lg transition-all transform hover:scale-105 active:scale-95 flex items-center gap-3 ${
              isRecording 
                ? 'bg-red-500 hover:bg-red-600 shadow-lg shadow-red-500/20' 
                : 'bg-blue-600 hover:bg-blue-700 shadow-lg shadow-blue-600/20'
            }`}
          >
            {isRecording ? (
              <>
                <div className="w-3 h-3 bg-white rounded-full animate-pulse" />
                Stop Recording
              </>
            ) : (
              <>
                <svg className="w-6 h-6" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 11a7 7 0 01-7 7m0 0a7 7 0 01-7-7m7 7v4m0 0H8m4 0h4m-4-8a3 3 0 01-3-3V5a3 3 0 116 0v6a3 3 0 01-3 3z" />
                </svg>
                Start Recording
              </>
            )}
          </button>
        </div>

        <div className="bg-slate-800 rounded-2xl p-6 shadow-xl border border-slate-700 min-h-[300px] flex flex-col">
          <div className="flex-1 space-y-4 overflow-y-auto max-h-[500px] mb-4 p-2 custom-scrollbar">
            {history.map((text, i) => (
              <p key={i} className="text-slate-200 leading-relaxed text-lg">
                {text}
              </p>
            ))}
            {partialResult && (
              <p className="text-slate-400 italic text-lg animate-in fade-in duration-300">
                {partialResult}...
              </p>
            )}
            {!isRecording && history.length === 0 && (
              <div className="h-full flex flex-col items-center justify-center text-slate-500 space-y-2 opacity-50 mt-12">
                <svg className="w-12 h-12" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M8 12h.01M12 12h.01M16 12h.01M21 12c0 4.418-4.03 8-9 8a9.863 9.863 0 01-4.255-.949L3 20l1.395-3.72C3.512 15.042 3 13.574 3 12c0-4.418 4.03-8 9-8s9 3.582 9 8z" />
                </svg>
                <p>Transcription results will appear here</p>
              </div>
            )}
          </div>
          
          {history.length > 0 && (
            <button 
              onClick={() => setHistory([])}
              className="text-xs text-slate-500 hover:text-slate-300 transition-colors uppercase tracking-widest font-bold self-end"
            >
              Clear History
            </button>
          )}
        </div>
      </main>

      <footer className="mt-12 text-center text-slate-600 text-xs">
        <p>Ensure your mic is connected and background service is running on :8080</p>
      </footer>
    </div>
  );
};

export default App;
