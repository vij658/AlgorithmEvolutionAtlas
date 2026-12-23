<!-- V1 · 2026-12-23 16:03 CST -->
# DS-P9-001 · Draw what was asked aloud

## The ask

Someone says a request of about five seconds, such as a picture they want. The system writes the words down, makes four candidate pictures of 256 by 256 colour pixels, and returns the one whose content fits the words best. Audio arrives at 16000 samples a second. The picture code keeps 4 numbers for each tile of 8 by 8 pixels, sampling takes 50 steps with guidance, and the caption is held at 20 word positions. All sizes are choices for this exercise.

## The walk

The data flow through these blocks, in order.

1. B-audio-spectrogram turns the wave into frames of frequency strengths, windows of 400 samples moved 160 at a time.
2. B-speech-to-text encodes the frames once and writes the words of the request.
3. B-latent-autoencoder and B-variational-latent were trained beforehand to squeeze pictures into a code that a random draw can decode.
4. B-forward-noising sets the schedule, and B-reverse-sampling walks each candidate from pure noise in the code back to step 0.
5. B-diffusion-transformer is the denoiser. It cuts the noisy code into squares with the cutting of B-image-patches and runs the blocks of B-patch-transformer over them.
6. B-text-conditioning lets the code cells attend to the words, and B-guidance-strength runs every step twice, with the words and with a blank request, and pushes away from the second.
7. B-latent-diffusion decodes each finished code once into pixels.
8. B-image-text-contrast places the four pictures and the written request in one space and returns the picture with the largest dot product.

## The numbers

The five second request gives 498 spectrogram frames (drill DR-P9-046). That is a short clip, so the speech encoder costs little next to the picture work.

Each candidate is a code of 4096 numbers (drill DR-P9-018), 48 times fewer than its pixels (drill DR-P9-019). The denoiser sees it as 256 tokens (drill DR-P9-020) of 16 numbers (drill DR-P9-021).

Guidance doubles the passes, 100 per candidate (drill DR-P9-014) and 400 for all four (drill DR-P9-047). Over all four, the cross attention of one head in one layer forms 8192000 scores between the 32 by 32 code cells and the 20 word positions (drill DR-P9-048). That counts one query per code cell, as the class of B-text-conditioning does; if the denoiser attended from its 256 tokens instead, the count would be a quarter of it.

The denoiser passes 1638400 code numbers in all (drill DR-P9-049). On the pixels it would pass 78643200 (drill DR-P9-050). These count numbers moved through the model, not its multiply-adds, and no time is promised until a pass is measured.

The final choice costs four dot products, one per candidate. A wrong transcription cannot be fixed by any of the later steps, so the written words are shown to the person before the pictures are made, and they can correct them.

## What can go wrong

The speech model may write fluent words for a clip of silence; check for speech before the request goes on. The decoder of the code sets the best detail any candidate can have. Guidance that is too strong makes the four candidates look alike, which defeats the point of choosing among them. The contrast model ranks by what the shared space learned to match; it can prefer a picture that names the request's objects but gets their arrangement wrong.

## Alternatives not taken

- Denoise the pixels directly. It avoids the squeeze, but every pass would carry 48 times as many numbers.
- Sample with flow matching. Straighter paths could cut the 50 steps, but the step count must then be tested afresh on this data, so the design keeps the schedule it has numbers for.
- Condition the denoiser on the audio itself and skip the words. It saves a model, but the person can no longer see and correct what was understood.
- Make one candidate instead of four. It costs a quarter, but then nothing checks the picture against the request.
