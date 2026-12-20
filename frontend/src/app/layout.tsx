export const metadata = {
  title: 'TraceChain — Product Traceability System',
  description: 'Lot genealogy, supplier certificates, checkpoints, and recall simulation'
};

export default function RootLayout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="en">
      <body style={{ margin: 0, background: '#090d16', color: '#e2e8f0', fontFamily: 'Inter, system-ui, sans-serif' }}>
        {children}
      </body>
    </html>
  );
}
