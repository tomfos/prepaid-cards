import { Component, ElementRef, OnDestroy, input, output, signal, viewChild } from "@angular/core";
import { AppIcon } from "../icon/icon";

export type ModeCapture = "camera" | "fichier";

/**
 * Capture d'image directement depuis le navigateur (EF-KYC-02) :
 * - mode "camera" : ouvre le flux webcam et prend un instantané (selfie) ;
 * - mode "fichier" : dépôt/sélection d'une photo (CNI recto/verso).
 *
 * Émet une Data URL (image encodée) — jamais transmise telle quelle au
 * backend réel : ce composant simule uniquement la capture, le dépôt vers
 * MinIO se fait côté service (DossierKycService).
 */
@Component({
  selector: "app-file-capture",
  imports: [AppIcon],
  templateUrl: "./file-capture.html",
  styleUrl: "./file-capture.scss",
})
export class FileCapture implements OnDestroy {
  readonly titre = input.required<string>();
  readonly mode = input<ModeCapture>("fichier");
  readonly capture = output<string | null>();

  private readonly video = viewChild<ElementRef<HTMLVideoElement>>("video");
  private readonly canvas = viewChild<ElementRef<HTMLCanvasElement>>("canvas");

  readonly apercu = signal<string | null>(null);
  readonly cameraActive = signal(false);
  readonly erreurCamera = signal<string | null>(null);
  private flux: MediaStream | null = null;

  async demarrerCamera(): Promise<void> {
    this.erreurCamera.set(null);
    try {
      this.flux = await navigator.mediaDevices.getUserMedia({ video: { facingMode: "user" } });
      this.cameraActive.set(true);
      queueMicrotask(() => {
        const v = this.video()?.nativeElement;
        if (v && this.flux) {
          v.srcObject = this.flux;
          v.play();
        }
      });
    } catch {
      this.erreurCamera.set("Caméra indisponible ou accès refusé. Vous pouvez importer une photo à la place.");
    }
  }

  capturerPhoto(): void {
    const v = this.video()?.nativeElement;
    const c = this.canvas()?.nativeElement;
    if (!v || !c) return;
    c.width = v.videoWidth;
    c.height = v.videoHeight;
    const ctx = c.getContext("2d");
    ctx?.drawImage(v, 0, 0);
    const dataUrl = c.toDataURL("image/jpeg", 0.85);
    this.apercu.set(dataUrl);
    this.capture.emit(dataUrl);
    this.arreterCamera();
  }

  surFichierSelectionne(evenement: Event): void {
    const input = evenement.target as HTMLInputElement;
    const fichier = input.files?.[0];
    if (!fichier) return;
    const lecteur = new FileReader();
    lecteur.onload = () => {
      const dataUrl = lecteur.result as string;
      this.apercu.set(dataUrl);
      this.capture.emit(dataUrl);
    };
    lecteur.readAsDataURL(fichier);
  }

  effacer(): void {
    this.apercu.set(null);
    this.capture.emit(null);
    this.arreterCamera();
  }

  arreterCamera(): void {
    this.flux?.getTracks().forEach((t) => t.stop());
    this.flux = null;
    this.cameraActive.set(false);
  }

  ngOnDestroy(): void {
    this.arreterCamera();
  }
}
