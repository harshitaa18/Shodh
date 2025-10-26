import './globals.css'

export const metadata = {
  title: 'Shodh-a-Code Contest Platform',
  description: 'Live coding contest platform',
}

export default function RootLayout({ children }) {
  return (
    <html lang="en">
      <body>{children}</body>
    </html>
  )
}

