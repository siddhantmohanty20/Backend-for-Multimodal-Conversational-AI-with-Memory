package com.siddhant.springAICode;

import org.springframework.ai.audio.transcription.AudioTranscriptionPrompt;
import org.springframework.ai.openai.OpenAiAudioSpeechModel;
import org.springframework.ai.openai.OpenAiAudioSpeechOptions;
import org.springframework.ai.openai.OpenAiAudioTranscriptionModel;
import org.springframework.ai.openai.OpenAiAudioTranscriptionOptions;
import org.springframework.ai.openai.api.OpenAiAudioApi;
import org.springframework.ai.openai.audio.speech.SpeechPrompt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class AudioGenController {

    private final OpenAiAudioTranscriptionModel audioModel;

    private final OpenAiAudioSpeechModel audioSpeechModel;

    public AudioGenController(OpenAiAudioSpeechModel audioSpeechModel,OpenAiAudioTranscriptionModel audioModel){
        this.audioModel = audioModel;
        this.audioSpeechModel = audioSpeechModel;
    }

    @PostMapping("/api/stt")
    public String speechToText(@RequestParam MultipartFile file){
        OpenAiAudioTranscriptionOptions options = OpenAiAudioTranscriptionOptions.builder()
                //.language("es")
                .responseFormat(OpenAiAudioApi.TranscriptResponseFormat.SRT) //converts the speech to text and then assign a timestamp to it.
                .build();
        AudioTranscriptionPrompt prompt = new AudioTranscriptionPrompt(file.getResource(),options);
        return audioModel.call(prompt).getResult().getOutput();
    }

    @PostMapping("/api/tts")
    public byte[] textToSpeech(@RequestParam String text){
        OpenAiAudioSpeechOptions audioSpeechOptions = OpenAiAudioSpeechOptions.builder()
                .speed(1.25f)
                .voice(OpenAiAudioApi.SpeechRequest.Voice.ASH)
                .build();
        SpeechPrompt prompt = new SpeechPrompt(text);
        return audioSpeechModel.call(prompt).getResult().getOutput();
    }
}
