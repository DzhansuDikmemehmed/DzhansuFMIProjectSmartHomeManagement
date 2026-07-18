import { Component } from '@angular/core';
import { MatFormField, MatLabel } from '@angular/material/form-field';
import { MatIcon } from "@angular/material/icon";
import {  MatInputModule } from '@angular/material/input';
import { MatIconModule } from '@angular/material/icon';
import { MatButtonModule } from "@angular/material/button";

@Component({
  selector: 'app-topbar',
  imports: [MatFormField, MatLabel, MatIcon, MatInputModule, MatIconModule, MatButtonModule],
  templateUrl: './topbar.html',
  styleUrl: './topbar.css',
})
export class Topbar {
onSearch(query: string){
  console.log('Search query:', query)
  //TODO
}
}
