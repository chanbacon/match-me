import { createRoot } from 'react-dom/client';
import { RouterProvider } from 'react-router-dom';

import { AuthProvider } from './providers/AuthProvider';
import { router } from "./routers";

createRoot(document.getElementById('root')!).render(
  <AuthProvider>
    <RouterProvider router={router} />  
  </AuthProvider>
);
