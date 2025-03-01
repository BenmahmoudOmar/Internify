import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { BackOfficeLayoutComponent } from './back-office-layout/back-office-layout.component';  // Import the layout component
import { DashboardComponent } from './dashboard/dashboard.component';
import { UserComponent } from './user/user.component';



const routes: Routes = [
  {
    path: '', component: BackOfficeLayoutComponent, children: [
      { path: '', component: DashboardComponent },
      { path: 'User', component: UserComponent },

    ]
  }
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
export class BackOfficeRoutingModule { }
