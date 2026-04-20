import { AuthProvider, useAuth } from "./providers/AuthProvider";
import LoginPage from "../widgets/auth/ui/LoginPage";
import DashboardPage from "../widgets/dashboard/ui/DashboardPage";
import { TenantProvider } from "./providers/TenantProvider";

function AppContent() {
  const { isAuthenticated } = useAuth();
  return isAuthenticated ? <DashboardPage /> : <LoginPage />;
}

export default function App() {
  return (
    <TenantProvider>
      <AuthProvider>
        <AppContent />
      </AuthProvider>
    </TenantProvider>
  );
}
