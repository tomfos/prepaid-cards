import { Component, input } from "@angular/core";
import { EmptyState } from "../empty-state/empty-state";

@Component({
  selector: "app-table-shell",
  imports: [EmptyState],
  templateUrl: "./table-shell.html",
  styleUrl: "./table-shell.scss",
})
export class TableShell {
  readonly vide = input<boolean>(false);
  readonly messageVide = input<string>("Aucun résultat pour ces critères.");
  readonly iconeVide = input<string>("search");
}
