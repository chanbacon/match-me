import { createRoot } from 'react-dom/client';
import { RouterProvider } from 'react-router-dom';

import { AuthProvider } from './providers/AuthProvider';
import { router } from "./routers";
import { WebSocketProvider } from './providers/WebSocketProvider';
import { QueryProvider } from './providers/QueryProvider';

createRoot(document.getElementById('root')!).render(
  <QueryProvider>
    <AuthProvider>
      <WebSocketProvider>
        <RouterProvider router={router} />  
      </WebSocketProvider>    
    </AuthProvider>
  </QueryProvider>
);
