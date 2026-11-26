package id.mangkal.voice;

import java.util.Optional;

interface SpeechSynthesizer {

    Optional<byte[]> synthesize(String text);
}
