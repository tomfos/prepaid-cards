import { Component, inject } from "@angular/core";
import { ConfirmDialogService } from "./confirm-dialog.service";
import { AppIcon } from "../icon/icon";

@Component({
  selector: "app-confirm-dialog",
  imports: [AppIcon],
  templateUrl: "./confirm-dialog.html",
  styleUrl: "./confirm-dialog.scss",
})
export class ConfirmDialog {
  readonly service = inject(ConfirmDialogService);
}
