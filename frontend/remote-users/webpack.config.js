const HtmlWebpackPlugin = require('html-webpack-plugin');
const ModuleFederationPlugin = require('webpack/lib/container/ModuleFederationPlugin');
const path = require('path');
const deps = require('./package.json').dependencies;

module.exports = {
    entry: './src/index',
    mode: 'development',
    devServer: {
        static: { directory: path.join(__dirname, 'public') },
        port: 3001, // Inny port niż Host!
        historyApiFallback: true,
        headers: { "Access-Control-Allow-Origin": "*" }, // Ważne dla Module Federation
    },
    output: {
        publicPath: 'http://localhost:3001/',
    },
    module: {
        rules: [
            {
                test: /\.jsx?$/,
                loader: 'babel-loader',
                exclude: /node_modules/,
                options: { presets: ['@babel/preset-react'] },
            },
            { test: /\.css$/i, use: ["style-loader", "css-loader"] },
        ],
    },
    plugins: [
        new ModuleFederationPlugin({
            name: 'remoteItems', // Nazwa unikalna
            filename: 'remoteEntry.js', // Plik wejściowy dla Hosta
            exposes: {
                // Co udostępniamy światu?
                './ItemsList': './src/ItemsList',
            },
            shared: {
                ...deps,
                react: { singleton: true, requiredVersion: deps.react },
                "react-dom": { singleton: true, requiredVersion: deps["react-dom"] },
            },
        }),
        new HtmlWebpackPlugin({ template: './public/index.html' }),
    ],
    resolve: { extensions: ['.js', '.jsx'] },
};