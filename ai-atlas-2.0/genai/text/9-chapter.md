<!-- V1 · 2026-12-23 15:27 CST -->
# Layer 9 · Other modalities

Everything so far read and wrote text. A picture has no words: it is a grid of hundreds of thousands of numbers, and the things worth saying about it are spread across many of them at once. Sound is no better, with thousands of samples every second. The repair is to cut the signal into pieces a model can handle, and to learn to make it by removing noise.

To make a picture, first destroy one (B-forward-noising) and train a model to say what was added (B-denoising-objective). Then walk back from static, a little at a time (B-reverse-sampling), or learn straight paths instead (B-flow-matching). A request can be followed harder (B-guidance-strength). Pixels are wasteful to denoise, so squeeze them into a code (B-latent-autoencoder), shape that code so it can be sampled (B-variational-latent), and denoise there (B-latent-diffusion). To read a picture, cut it into patches (B-image-patches) and let them attend to one another (B-patch-transformer); the same stack can be the denoiser (B-diffusion-transformer).

Then the kinds meet. Pictures and captions share one space (B-image-text-contrast), patches sit among the words of a language model (B-images-in-language-models), and words steer the denoiser (B-text-conditioning). Sound becomes a picture of frequencies (B-audio-spectrogram), is written down (B-speech-to-text), turned into ids (B-audio-codec-tokens) and spoken (B-text-to-speech). Video is patched across time as well (B-video-patches).

What breaks next: each block works alone on a page. A real service has to join them under limits of time, memory and trust, which is the work of the designs.
