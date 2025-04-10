import { Component, OnInit } from '@angular/core';
import { TokenStorageService } from '../_services/token-storage.service';
import {MatDialog} from "@angular/material/dialog";
import { ReclamationService } from '../_services/reclamation.service';





@Component({
  selector: 'app-navbar',
  templateUrl: './navbar.component.html',
  styleUrls: ['./navbar.component.css']
})
export class NavbarComponent implements OnInit {
/////
  isShown: boolean = false ; // hidden by default
  errorMessage: string;
  resolvedReclamations: any[];
  toggleShow() {
    this.isShown = ! this.isShown;

  }
/////
  private roles: string[] = [];
  isLoggedIn = false;
  showAdminBoard = false;
  showModeratorBoard = false;
  username?: string;
  user =  this.tokenStorageService.getUser();
  admin : any ;
  userResolvedReclamations: any[] = [];
  currentUsername: string = '';






  constructor(private tokenStorageService: TokenStorageService,private dialog: MatDialog,private ReclamationService: ReclamationService) { }


   showMessage = false;
  notificationCount = 1; 
   // This is the total count of notifications triggered

  // Toggle visibility of the message box and increase notification count
  toggleMessage() {
    this.showMessage = !this.showMessage;

  }



  ngOnInit(): void {

    

   
    this.isLoggedIn = !!this.tokenStorageService.getToken();
  
    if (this.isLoggedIn) {
      const user = this.tokenStorageService.getUser();
      
      // Extract role names as an array
     
  
      // Show admin board if the user has the admin role
      this.showAdminBoard = user.roles.includes('ROLE_ADMIN');
  
      this.username = user.username;


      this.ReclamationService.readResolvedReclamations().subscribe({
        next: (saveData) => {
          this.resolvedReclamations = saveData;

          this.userResolvedReclamations = saveData.filter(
            (reclamation: any) => reclamation.user?.username === user.username
          );

          this.notificationCount = this.userResolvedReclamations.length;

          console.log(this.userResolvedReclamations); // <-- Move this INSIDE the subscription
        },
        error: (err) => {
          console.error('Error fetching resolved reclamations', err);
        }
      });
      
    
     
    }
  }
  

logout(): void {
    this.tokenStorageService.signOut();
    window.location.reload();
  }

  handleNotificationClick() {
    this.showMessage = !this.showMessage;
  
    if (this.notificationCount > 0) {
      this.ReclamationService.deleteResolvedReclamations().subscribe({
        next: () => {
          this.resolvedReclamations = [];
          this.notificationCount = 0;
          console.log('Resolved reclamations cleared.');
        },
        error: (err) => {
          this.resolvedReclamations = [];
          this.notificationCount = 0;
          console.log('Resolved reclamations cleared.');        }
      });
    }}




  openAddDialog() {
   

   
  }}

