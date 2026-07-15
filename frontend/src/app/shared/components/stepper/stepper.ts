import { Component, input } from "@angular/core";
import { AppIcon } from "../icon/icon";

export interface EtapeStepper {
  titre: string;
  sousTitre?: string;
}

@Component({
  selector: "app-stepper",
  imports: [AppIcon],
  templateUrl: "./stepper.html",
  styleUrl: "./stepper.scss",
})
export class Stepper {
  readonly etapes = input.required<EtapeStepper[]>();
  readonly etapeActive = input<number>(0);
}
